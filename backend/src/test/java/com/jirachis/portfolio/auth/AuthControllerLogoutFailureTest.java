package com.jirachis.portfolio.auth;

import com.jirachis.portfolio.activity.ActivityService;
import com.jirachis.portfolio.admin.Administrator;
import com.jirachis.portfolio.admin.AdministratorRepository;
import com.jirachis.portfolio.common.InMemoryRateLimiter;
import com.jirachis.portfolio.security.JwtService;
import com.jirachis.portfolio.security.TokenRevocationService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AuthControllerLogoutFailureTest {

    private static final String JWT_SECRET = "a".repeat(64);

    @Test
    void propagatesRevocationWriteFailureAndStillExpiresAuthenticationCookie() {
        TokenRevocationService tokenRevocationService =
                mock(TokenRevocationService.class);
        doThrow(new DataAccessResourceFailureException(
                "Simulated revocation-store outage."
        )).when(tokenRevocationService)
                .revoke(anyString(), any(Instant.class));

        JwtService jwtService = new JwtService(JWT_SECRET, 60);
        String token = jwtService.issue(new Administrator(
                "logout-failure@example.test",
                "test-password-hash",
                "Logout Failure Test"
        ));

        AuthController controller = new AuthController(
                mock(AdministratorRepository.class),
                mock(PasswordEncoder.class),
                jwtService,
                tokenRevocationService,
                mock(InMemoryRateLimiter.class),
                mock(ActivityService.class),
                false,
                "Lax"
        );

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("portfolio_auth", token));
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThrows(
                DataAccessResourceFailureException.class,
                () -> controller.logout(request, response)
        );

        verify(tokenRevocationService).revoke(anyString(), any(Instant.class));

        String setCookie = response.getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);
        assertTrue(setCookie.startsWith("portfolio_auth="));
        assertTrue(setCookie.contains("Max-Age=0"));
        assertTrue(setCookie.contains("HttpOnly"));
        assertTrue(setCookie.contains("Path=/"));
        assertTrue(setCookie.contains("SameSite=Lax"));
    }
}
