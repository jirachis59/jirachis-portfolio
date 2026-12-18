package com.jirachis.portfolio.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Arrays;
import java.util.List;

@Component
@Profile("prod")
public class ProductionSecurityConfigurationValidator {

    public ProductionSecurityConfigurationValidator(
            @Value("${app.cookie.secure}") boolean cookieSecure,
            @Value("${app.cookie.same-site}") String cookieSameSite,
            @Value("${app.cors.allowed-origins}") String allowedOrigins
    ) {
        validateCookieSecurity(cookieSecure, cookieSameSite);
        validateCorsOrigins(allowedOrigins);
    }

    private void validateCookieSecurity(
            boolean cookieSecure,
            String cookieSameSite
    ) {
        if (!cookieSecure) {
            throw new IllegalStateException(
                    "Production requires COOKIE_SECURE=true."
            );
        }

        String sameSite = cookieSameSite.trim();

        if (!List.of("Strict", "Lax", "None").contains(sameSite)) {
            throw new IllegalStateException(
                    "COOKIE_SAME_SITE must be Strict, Lax, or None."
            );
        }

        if ("None".equals(sameSite) && !cookieSecure) {
            throw new IllegalStateException(
                    "SameSite=None requires Secure cookies."
            );
        }
    }

    private void validateCorsOrigins(String allowedOrigins) {
        if (allowedOrigins == null || allowedOrigins.isBlank()) {
            throw new IllegalStateException(
                    "CORS_ALLOWED_ORIGINS must be configured in production."
            );
        }

        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isBlank())
                .toList();

        if (origins.isEmpty()) {
            throw new IllegalStateException(
                    "At least one production CORS origin is required."
            );
        }

        for (String origin : origins) {
            validateHttpsOrigin(origin);
        }
    }

    private void validateHttpsOrigin(String origin) {
        try {
            URI uri = URI.create(origin);

            boolean valid = "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && !uri.getHost().isBlank()
                    && uri.getRawUserInfo() == null
                    && (uri.getRawPath() == null
                        || uri.getRawPath().isEmpty())
                    && uri.getRawQuery() == null
                    && uri.getRawFragment() == null;

            if (!valid || origin.contains("*")) {
                throw new IllegalStateException(
                        "Production CORS origins must be exact HTTPS origins: "
                                + origin
                );
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "Invalid production CORS origin: " + origin,
                    exception
            );
        }
    }
}
