package com.jirachis.portfolio.security;

import com.jayway.jsonpath.JsonPath;
import com.jirachis.portfolio.admin.Administrator;
import com.jirachis.portfolio.admin.AdministratorRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JwtRevocationPostgresIT {

    private static final String TEST_DATABASE_NAME = "portfolio_a6_it";
    private static final String DATABASE_URL_ENV = "PORTFOLIO_A6_IT_DB_URL";
    private static final String DATABASE_USERNAME_ENV = "PORTFOLIO_A6_IT_DB_USERNAME";
    private static final String DATABASE_PASSWORD_ENV = "PORTFOLIO_A6_IT_DB_PASSWORD";

    @DynamicPropertySource
    static void configurePostgres(DynamicPropertyRegistry registry) {
        String databaseUrl = requiredEnvironmentVariable(DATABASE_URL_ENV);
        requireDedicatedDatabase(databaseUrl);

        String username = requiredEnvironmentVariable(DATABASE_USERNAME_ENV);
        String password = requiredEnvironmentVariable(DATABASE_PASSWORD_ENV);

        registry.add("spring.datasource.url", () -> databaseUrl);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.datasource.username", () -> username);
        registry.add("spring.datasource.password", () -> password);
        registry.add("spring.flyway.enabled", () -> true);
        registry.add("spring.flyway.locations", () -> "classpath:db/migration");
        registry.add("spring.flyway.baseline-on-migrate", () -> false);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AdministratorRepository administrators;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @BeforeEach
    void requireDedicatedDatabaseConnection() {
        String currentDatabase = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        assertEquals(TEST_DATABASE_NAME, currentDatabase);
    }

    @Test
    void logoutCommitsRevocationAndRejectsTheExactPreviouslyIssuedJwt()
            throws Exception {

        String email = uniqueEmail();
        String password = "a6-it-password-" + UUID.randomUUID();

        administrators.save(new Administrator(
                email,
                passwordEncoder.encode(password),
                "A6 Revocation Integration Test"
        ));

        CsrfRequest csrfForLogin = fetchCsrfToken();

        MvcResult login = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .cookie(csrfForLogin.cookie())
                                .header("X-XSRF-TOKEN", csrfForLogin.token())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "email": "%s",
                                            "password": "%s"
                                        }
                                        """.formatted(email, password))
                )
                .andExpect(status().isOk())
                .andReturn();

        Cookie authenticationCookie =
                login.getResponse().getCookie("portfolio_auth");
        assertNotNull(authenticationCookie);
        assertTrue(authenticationCookie.isHttpOnly());
        assertEquals("/", authenticationCookie.getPath());
        assertEquals("Lax", authenticationCookie.getAttribute("SameSite"));
        assertFalse(authenticationCookie.getSecure());

        String authenticationSetCookie = findSetCookie(login, "portfolio_auth");
        assertNotNull(authenticationSetCookie);
        assertTrue(authenticationSetCookie.contains(
                "Max-Age=" + jwtService.getExpirationSeconds()
        ));

        var claims = jwtService.parse(authenticationCookie.getValue());
        assertEquals(email, claims.getSubject());
        assertNotNull(claims.getExpiration());
        assertNotNull(claims.getId());
        UUID.fromString(claims.getId());

        mockMvc.perform(
                        get("/api/v1/admin/me")
                                .cookie(authenticationCookie)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));

        CsrfRequest csrfForLogout = fetchCsrfToken();

        MvcResult logout = mockMvc.perform(
                        post("/api/v1/auth/logout")
                                .cookie(authenticationCookie, csrfForLogout.cookie())
                                .header("X-XSRF-TOKEN", csrfForLogout.token())
                )
                .andExpect(status().isOk())
                .andReturn();

        String clearedCookie = findSetCookie(logout, "portfolio_auth");
        assertNotNull(clearedCookie);
        assertTrue(clearedCookie.contains("Max-Age=0"));
        assertTrue(clearedCookie.contains("HttpOnly"));
        assertTrue(clearedCookie.contains("Path=/"));
        assertTrue(clearedCookie.contains("SameSite=Lax"));

        String tokenId = claims.getId();
        Timestamp persistedExpiration = jdbcTemplate.queryForObject(
                """
                SELECT expires_at
                FROM revoked_tokens
                WHERE token_id = ?
                """,
                Timestamp.class,
                tokenId
        );
        Timestamp persistedRevocationTime = jdbcTemplate.queryForObject(
                """
                SELECT revoked_at
                FROM revoked_tokens
                WHERE token_id = ?
                """,
                Timestamp.class,
                tokenId
        );

        assertNotNull(persistedExpiration);
        assertNotNull(persistedRevocationTime);
        assertEquals(
                claims.getExpiration().toInstant(),
                persistedExpiration.toInstant()
        );

        mockMvc.perform(
                        get("/api/v1/admin/me")
                                .cookie(authenticationCookie)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsExpiredSignedJwtForAnExistingEnabledAdministrator()
            throws Exception {

        String email = uniqueEmail();
        administrators.save(new Administrator(
                email,
                passwordEncoder.encode("expired-token-test-password"),
                "A6 Expired Token Integration Test"
        ));

        Instant expiration = Instant.now().minusSeconds(120);
        String expiredToken = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(email)
                .claim("role", "ADMIN")
                .issuedAt(Date.from(expiration.minusSeconds(60)))
                .expiration(Date.from(expiration))
                .signWith(Keys.hmacShaKeyFor(
                        jwtSecret.getBytes(StandardCharsets.UTF_8)
                ))
                .compact();

        mockMvc.perform(
                        get("/api/v1/admin/me")
                                .cookie(new MockCookie(
                                        "portfolio_auth",
                                        expiredToken
                                ))
                )
                .andExpect(status().isForbidden());
    }

    private CsrfRequest fetchCsrfToken() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();

        Cookie csrfCookie = result.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(csrfCookie);

        String csrfToken = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.token"
        );

        return new CsrfRequest(
                new MockCookie(csrfCookie.getName(), csrfCookie.getValue()),
                csrfToken
        );
    }

    private String uniqueEmail() {
        return "a6-it-" + UUID.randomUUID() + "@example.test";
    }

    private String findSetCookie(MvcResult result, String cookieName) {
        String prefix = cookieName + "=";

        return result.getResponse()
                .getHeaders(HttpHeaders.SET_COOKIE)
                .stream()
                .filter(header -> header.startsWith(prefix))
                .findFirst()
                .orElse(null);
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required integration-test environment variable is missing: "
                            + name
            );
        }

        return value;
    }

    private static void requireDedicatedDatabase(String databaseUrl) {
        URI uri;
        try {
            if (!databaseUrl.startsWith("jdbc:")) {
                throw new IllegalArgumentException();
            }
            uri = URI.create(databaseUrl.substring("jdbc:".length()));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "Integration-test JDBC URL is invalid."
            );
        }

        if (!"postgresql".equals(uri.getScheme())
                || !("/" + TEST_DATABASE_NAME).equals(uri.getPath())) {
            throw new IllegalStateException(
                    "Integration tests may connect only to database "
                            + TEST_DATABASE_NAME
                            + "."
            );
        }
    }

    private record CsrfRequest(MockCookie cookie, String token) {
    }
}
