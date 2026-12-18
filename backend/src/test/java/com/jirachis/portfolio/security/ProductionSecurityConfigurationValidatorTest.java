
package com.jirachis.portfolio.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductionSecurityConfigurationValidatorTest {

    @Test
    void acceptsSecureCookiesAndValidHttpsOrigin() {
        assertDoesNotThrow(() ->
                new ProductionSecurityConfigurationValidator(
                        true,
                        "Lax",
                        "https://portfolio.example.com"
                )
        );
    }

    @Test
    void acceptsMultipleValidHttpsOrigins() {
        assertDoesNotThrow(() ->
                new ProductionSecurityConfigurationValidator(
                        true,
                        "Strict",
                        "https://portfolio.example.com, https://admin.example.com"
                )
        );
    }

    @Test
    void rejectsInsecureProductionCookies() {
        assertThrows(IllegalStateException.class, () ->
                new ProductionSecurityConfigurationValidator(
                        false,
                        "Lax",
                        "https://portfolio.example.com"
                )
        );
    }

    @Test
    void rejectsInvalidSameSiteValue() {
        assertThrows(IllegalStateException.class, () ->
                new ProductionSecurityConfigurationValidator(
                        true,
                        "Invalid",
                        "https://portfolio.example.com"
                )
        );
    }

    @Test
    void rejectsMissingCorsOrigins() {
        assertThrows(IllegalStateException.class, () ->
                new ProductionSecurityConfigurationValidator(
                        true,
                        "Lax",
                        ""
                )
        );
    }

    @Test
    void rejectsHttpCorsOrigin() {
        assertThrows(IllegalStateException.class, () ->
                new ProductionSecurityConfigurationValidator(
                        true,
                        "Lax",
                        "http://portfolio.example.com"
                )
        );
    }

    @Test
    void rejectsWildcardCorsOrigin() {
        assertThrows(IllegalStateException.class, () ->
                new ProductionSecurityConfigurationValidator(
                        true,
                        "Lax",
                        "https://*.example.com"
                )
        );
    }

    @Test
    void rejectsCorsOriginContainingPath() {
        assertThrows(IllegalStateException.class, () ->
                new ProductionSecurityConfigurationValidator(
                        true,
                        "Lax",
                        "https://portfolio.example.com/dashboard"
                )
        );
    }
}
