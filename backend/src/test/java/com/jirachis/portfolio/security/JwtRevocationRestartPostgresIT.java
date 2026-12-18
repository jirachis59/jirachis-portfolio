package com.jirachis.portfolio.security;

import com.jirachis.portfolio.PortfolioApiApplication;
import com.jirachis.portfolio.admin.Administrator;
import com.jirachis.portfolio.admin.AdministratorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpCookie;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtRevocationRestartPostgresIT {

    private static final String TEST_DATABASE_NAME = "portfolio_a6_it";
    private static final String DATABASE_URL_ENV = "PORTFOLIO_A6_IT_DB_URL";
    private static final String DATABASE_USERNAME_ENV = "PORTFOLIO_A6_IT_DB_USERNAME";
    private static final String DATABASE_PASSWORD_ENV = "PORTFOLIO_A6_IT_DB_PASSWORD";
    private static final Pattern CSRF_TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");

    @Test
    void revocationPersistsAcrossAStoppedAndRestartedApplicationContext()
            throws Exception {

        String databaseUrl = requiredEnvironmentVariable(DATABASE_URL_ENV);
        requireDedicatedDatabase(databaseUrl);
        String username = requiredEnvironmentVariable(DATABASE_USERNAME_ENV);
        String password = requiredEnvironmentVariable(DATABASE_PASSWORD_ENV);

        String[] commonProperties = {
                "spring.datasource.url=" + databaseUrl,
                "spring.datasource.driver-class-name=org.postgresql.Driver",
                "spring.datasource.username=" + username,
                "spring.datasource.password=" + password,
                "spring.flyway.enabled=true",
                "spring.flyway.locations=classpath:db/migration",
                "spring.flyway.baseline-on-migrate=false",
                "spring.jpa.hibernate.ddl-auto=validate",
                "jwt.secret=test-only-signing-key-that-is-at-least-sixty-four-bytes-long-for-hmac-sha512",
                "jwt.expiration-minutes=60",
                "app.cookie.secure=false",
                "app.cookie.same-site=Lax",
                "app.cors.allowed-origins=http://localhost",
                "admin.bootstrap.email=",
                "admin.bootstrap.password=",
                "logging.level.org.springframework.security=TRACE",
                "logging.level.org.springframework.security.web.csrf=TRACE",
                "logging.level.org.springframework.security.web=TRACE",
                "logging.level.org.springframework.web=DEBUG",
                "server.port=0"
        };

        ConfigurableApplicationContext firstContext = startContext(commonProperties);
        try {
            JdbcTemplate firstJdbc = firstContext.getBean(JdbcTemplate.class);
            assertEquals(TEST_DATABASE_NAME, firstJdbc.queryForObject("SELECT current_database()", String.class));
            assertFlywayV4(firstJdbc);

            AdministratorRepository administrators =
                    firstContext.getBean(AdministratorRepository.class);
            PasswordEncoder passwordEncoder =
                    firstContext.getBean(PasswordEncoder.class);
            String email = "a6-restart-" + UUID.randomUUID() + "@example.test";
            String loginPassword = "restart-password-" + UUID.randomUUID();
            administrators.save(new Administrator(
                    email,
                    passwordEncoder.encode(loginPassword),
                    "A6 Restart Integration Test"
            ));

            int firstPort = Integer.parseInt(
                    firstContext.getEnvironment().getProperty("local.server.port")
            );
            String firstBaseUrl = "http://localhost:" + firstPort;
            CookieManager firstCookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
            TrackingCookieHandler trackingCookies = new TrackingCookieHandler(firstCookies);
            HttpClient firstHttp = HttpClient.newBuilder()
                    .cookieHandler(trackingCookies)
                    .build();

            String csrf = fetchCsrf(firstHttp, firstBaseUrl);
            HttpResponse<String> login = send(
                    firstHttp,
                    "POST",
                    firstBaseUrl + "/api/v1/auth/login",
                    "{\"email\":\"" + email + "\",\"password\":\"" + loginPassword + "\"}",
                    csrf,
                    "application/json"
            );
            assertEquals(200, login.statusCode());

            HttpCookie authenticationCookie = requireCookie(firstCookies, "portfolio_auth");
            String originalJwt = authenticationCookie.getValue();
            assertNotNull(originalJwt);

            HttpResponse<String> protectedBeforeLogout = send(
                    firstHttp,
                    "GET",
                    firstBaseUrl + "/api/v1/admin/me",
                    null,
                    null,
                    null
            );
            assertEquals(200, protectedBeforeLogout.statusCode());

            String logoutCsrf = fetchCsrf(firstHttp, firstBaseUrl);
            HttpCookie csrfCookie = requireCookie(firstCookies, "XSRF-TOKEN");
            requireCookie(firstCookies, "portfolio_auth");
            assertLogoutCookieEligibility(firstCookies, URI.create(firstBaseUrl + "/api/v1/auth/logout"));
            // Spring's SPA CSRF handler may expose a masked/resolved request token
            // while the repository cookie holds another representation. The request
            // must send the fresh JSON token as X-XSRF-TOKEN and the XSRF cookie.
            assertFalse(logoutCsrf.isBlank(), "fresh CSRF header token is blank");
            assertFalse(csrfCookie.getValue().isBlank(), "XSRF-TOKEN cookie is blank");

            trackingCookies.clearLastCookieNames();
            HttpResponse<String> logout = send(
                    firstHttp,
                    "POST",
                    firstBaseUrl + "/api/v1/auth/logout",
                    null,
                    csrfCookie.getValue(),
                    null
            );
            assertTrue(trackingCookies.lastCookieNames.contains("XSRF-TOKEN"),
                    "XSRF-TOKEN cookie was not transmitted to logout");
            assertTrue(trackingCookies.lastCookieNames.contains("portfolio_auth"),
                    "portfolio_auth cookie was not transmitted to logout");
            System.out.println("A6 restart logout: status=" + logout.statusCode()
                    + ", contentTypePresent=" + logout.headers().firstValue("Content-Type").isPresent());
            assertEquals(200, logout.statusCode());

            JwtService jwtService = firstContext.getBean(JwtService.class);
            String tokenId = jwtService.parse(originalJwt).getId();
            assertNotNull(tokenId);
            assertEquals(
                    1,
                    firstJdbc.queryForObject(
                            "SELECT COUNT(*) FROM revoked_tokens WHERE token_id = ?",
                            Integer.class,
                            tokenId
                    )
            );

            TokenRevocationService firstRevocationService =
                    firstContext.getBean(TokenRevocationService.class);

            firstContext.close();
            assertFalse(firstContext.isActive());

            ConfigurableApplicationContext restartedContext = startContext(commonProperties);
            try {
                JdbcTemplate restartedJdbc = restartedContext.getBean(JdbcTemplate.class);
                assertEquals(TEST_DATABASE_NAME,
                        restartedJdbc.queryForObject("SELECT current_database()", String.class));
                assertFlywayV4(restartedJdbc);
                assertEquals(
                        1,
                        restartedJdbc.queryForObject(
                                "SELECT COUNT(*) FROM revoked_tokens WHERE token_id = ?",
                                Integer.class,
                                tokenId
                        )
                );

                assertNotEquals(
                        firstRevocationService,
                        restartedContext.getBean(TokenRevocationService.class)
                );

                int restartedPort = Integer.parseInt(
                        restartedContext.getEnvironment().getProperty("local.server.port")
                );
                String restartedBaseUrl = "http://localhost:" + restartedPort;
                CookieManager restartedCookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
                restartedCookies.getCookieStore().add(
                        URI.create(restartedBaseUrl),
                        new HttpCookie("portfolio_auth", originalJwt)
                );
                HttpClient restartedHttp = HttpClient.newBuilder()
                        .cookieHandler(restartedCookies)
                        .build();

                HttpResponse<String> protectedAfterRestart = send(
                        restartedHttp,
                        "GET",
                        restartedBaseUrl + "/api/v1/admin/me",
                        null,
                        null,
                        null
                );
                assertEquals(403, protectedAfterRestart.statusCode());
            } finally {
                restartedContext.close();
            }
        } finally {
            if (firstContext.isActive()) {
                firstContext.close();
            }
        }
    }

    private static ConfigurableApplicationContext startContext(String[] properties) {
        String[] arguments = new String[properties.length];
        for (int i = 0; i < properties.length; i++) {
            arguments[i] = "--" + properties[i];
        }

        return new SpringApplicationBuilder(PortfolioApiApplication.class)
                .web(WebApplicationType.SERVLET)
                .run(arguments);
    }

    private static void assertFlywayV4(JdbcTemplate jdbcTemplate) {
        Integer v4Count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success AND version = '4'",
                Integer.class
        );
        assertEquals(1, v4Count);
    }

    private static String fetchCsrf(HttpClient client, String baseUrl) throws Exception {
        HttpResponse<String> response = send(
                client,
                "GET",
                baseUrl + "/api/v1/auth/csrf",
                null,
                null,
                null
        );
        assertEquals(200, response.statusCode());
        Matcher matcher = CSRF_TOKEN.matcher(response.body());
        assertTrue(matcher.find());
        return matcher.group(1);
    }

    private static HttpResponse<String> send(
            HttpClient client,
            String method,
            String url,
            String body,
            String csrfToken,
            String contentType
    ) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        if (csrfToken != null) {
            builder.header("X-XSRF-TOKEN", csrfToken);
        }
        if (contentType != null) {
            builder.header("Content-Type", contentType);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpCookie requireCookie(CookieManager cookies, String name) {
        return cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> name.equals(cookie.getName()))
                .findFirst()
                .orElseThrow();
    }

    private static void assertLogoutCookieEligibility(CookieManager cookies, URI logoutUri) {
        Set<String> applicableNames = cookies.getCookieStore().get(logoutUri).stream()
                .map(HttpCookie::getName)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        for (String name : List.of("XSRF-TOKEN", "portfolio_auth")) {
            assertTrue(applicableNames.contains(name), name + " is not applicable to logout URI");
        }

        for (HttpCookie cookie : cookies.getCookieStore().get(logoutUri)) {
            if (List.of("XSRF-TOKEN", "portfolio_auth").contains(cookie.getName())) {
                System.out.println("A6 restart cookie=" + cookie.getName()
                        + ", domain=" + cookie.getDomain()
                        + ", path=" + cookie.getPath()
                        + ", secure=" + cookie.getSecure());
            }
        }
    }

    private static final class TrackingCookieHandler extends CookieHandler {
        private final CookieManager delegate;
        private final Set<String> lastCookieNames = new LinkedHashSet<>();

        private TrackingCookieHandler(CookieManager delegate) {
            this.delegate = delegate;
        }

        @Override
        public Map<String, List<String>> get(
                URI uri,
                Map<String, List<String>> requestHeaders
        ) throws IOException {
            Map<String, List<String>> headers = delegate.get(uri, requestHeaders);
            lastCookieNames.clear();
            for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
                if ("Cookie".equalsIgnoreCase(entry.getKey())) {
                    for (String header : entry.getValue()) {
                        for (String part : header.split(";")) {
                            int separator = part.indexOf('=');
                            String name = separator < 0
                                    ? part.trim()
                                    : part.substring(0, separator).trim();
                            if (!name.isBlank()) {
                                lastCookieNames.add(name);
                            }
                        }
                    }
                }
            }
            return headers;
        }

        @Override
        public void put(URI uri, Map<String, List<String>> responseHeaders)
                throws IOException {
            delegate.put(uri, responseHeaders);
        }

        private void clearLastCookieNames() {
            lastCookieNames.clear();
        }
    }

    private static void requireDedicatedDatabase(String databaseUrl) {
        String jdbcUrl = databaseUrl.startsWith("jdbc:")
                ? databaseUrl.substring("jdbc:".length())
                : databaseUrl;
        URI uri = URI.create(jdbcUrl);
        String path = uri.getPath();
        assertNotNull(path);
        assertEquals("/" + TEST_DATABASE_NAME, path);
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        assertNotNull(value);
        assertFalse(value.isBlank());
        return value;
    }
}
