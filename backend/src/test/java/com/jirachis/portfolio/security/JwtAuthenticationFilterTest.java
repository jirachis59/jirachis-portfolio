
package com.jirachis.portfolio.security;

import com.jirachis.portfolio.admin.Administrator;
import com.jirachis.portfolio.admin.AdministratorRepository;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    private static final String JWT_SECRET = "a".repeat(64);

    @Mock
    private AdministratorRepository administrators;

    @Mock
    private TokenRevocationService tokenRevocationService;

    private JwtService jwtService;
    private JwtAuthenticationFilter filter;
    private Administrator administrator;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();

        jwtService = new JwtService(JWT_SECRET, 60);

        administrator = new Administrator(
                "admin@example.com",
                "test-password-hash",
                "Test Administrator"
        );

        filter = new JwtAuthenticationFilter(
                jwtService,
                administrators,
                tokenRevocationService
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticatesEnabledAdministratorWithValidToken() throws Exception {
        String token = jwtService.issue(administrator);

        when(tokenRevocationService.isRevoked(anyString()))
                .thenReturn(false);

        when(administrators.findByEmailIgnoreCase(administrator.getEmail()))
                .thenReturn(Optional.of(administrator));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new jakarta.servlet.http.Cookie(
                "portfolio_auth",
                token
        ));

        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (req, res) -> {};

        filter.doFilter(request, response, chain);

        assertNotNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(tokenRevocationService).isRevoked(anyString());
        verify(administrators).findByEmailIgnoreCase(administrator.getEmail());
    }

    @Test
    void rejectsRevokedTokenBeforeAdministratorLookup() throws Exception {
        String token = jwtService.issue(administrator);

        when(tokenRevocationService.isRevoked(anyString()))
                .thenReturn(true);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new jakarta.servlet.http.Cookie(
                "portfolio_auth",
                token
        ));

        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (req, res) -> {};

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(tokenRevocationService).isRevoked(anyString());
        verify(administrators, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    void rejectsInvalidJwt() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new jakarta.servlet.http.Cookie(
                "portfolio_auth",
                "invalid.jwt.token"
        ));

        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (req, res) -> {};

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(tokenRevocationService, never()).isRevoked(anyString());
        verify(administrators, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    void doesNotContinueAuthenticationWhenRevocationStoreFails() {
        String token = jwtService.issue(administrator);

        when(tokenRevocationService.isRevoked(anyString()))
                .thenThrow(new DataAccessResourceFailureException(
                        "Simulated revocation-store outage."
                ));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new jakarta.servlet.http.Cookie(
                "portfolio_auth",
                token
        ));

        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] filterChainInvoked = {false};
        FilterChain chain = (req, res) -> filterChainInvoked[0] = true;

        assertThrows(
                DataAccessResourceFailureException.class,
                () -> filter.doFilter(request, response, chain)
        );

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertFalse(filterChainInvoked[0]);
        verify(tokenRevocationService).isRevoked(anyString());
        verify(administrators, never()).findByEmailIgnoreCase(anyString());
    }
}
