
package com.jirachis.portfolio.auth;

import com.jirachis.portfolio.activity.ActivityService;
import com.jirachis.portfolio.admin.AdministratorRepository;
import com.jirachis.portfolio.common.RateLimiter;
import com.jirachis.portfolio.security.JwtService;
import com.jirachis.portfolio.security.TokenRevocationService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.DeferredCsrfToken;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AdministratorRepository administrators;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenRevocationService tokenRevocationService;
    private final RateLimiter rateLimiter;
    private final ActivityService activity;
    private final boolean cookieSecure;
    private final String cookieSameSite;

    public AuthController(
            AdministratorRepository administrators,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TokenRevocationService tokenRevocationService,
            RateLimiter rateLimiter,
            ActivityService activity,
            @Value("${app.cookie.secure}") boolean cookieSecure,
            @Value("${app.cookie.same-site}") String cookieSameSite
    ) {
        this.administrators = administrators;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenRevocationService = tokenRevocationService;
        this.rateLimiter = rateLimiter;
        this.activity = activity;
        this.cookieSecure = cookieSecure;
        this.cookieSameSite = cookieSameSite;
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(HttpServletRequest request) {

        Object deferredToken =
                request.getAttribute(DeferredCsrfToken.class.getName());

        if (!(deferredToken instanceof DeferredCsrfToken deferred)) {
            throw new IllegalStateException(
                    "CSRF filter did not provide a deferred token."
            );
        }

        var csrfToken = deferred.get();

        return new CsrfResponse(csrfToken.getToken());
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse response
    ) {

        if (!rateLimiter.allow(
                "login:" + servletRequest.getRemoteAddr(),
                10,
                Duration.ofMinutes(15)
        )) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many sign-in attempts. Try again later."
            );
        }

        var administrator = administrators
                .findByEmailIgnoreCase(request.email().trim())
                .filter(account ->
                        account.isEnabled()
                                && passwordEncoder.matches(
                                        request.password(),
                                        account.getPasswordHash()
                                )
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password."
                        )
                );

        activity.recordForAdministrator(
                administrator,
                "ADMIN_LOGIN",
                "administrator",
                administrator.getId(),
                Map.of()
        );

        ResponseCookie cookie = ResponseCookie
                .from("portfolio_auth", jwtService.issue(administrator))
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSameSite)
                .path("/")
                .maxAge(Duration.ofSeconds(jwtService.getExpirationSeconds()))
                .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );

        return new LoginResponse(
                administrator.getId(),
                administrator.getEmail(),
                administrator.getDisplayName(),
                administrator.getRole().name()
        );
    }

    @PostMapping("/logout")
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {

        try {
            Cookie[] cookies = request.getCookies();

            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("portfolio_auth".equals(cookie.getName())) {

                        try {
                            Claims claims = jwtService.parse(cookie.getValue());

                            String tokenId = claims.getId();

                            if (tokenId != null && !tokenId.isBlank()
                                    && claims.getExpiration() != null) {

                                tokenRevocationService.revoke(
                                        tokenId,
                                        claims.getExpiration().toInstant()
                                );
                            }

                        } catch (JwtException ignored) {
                            // Invalid or expired tokens cannot be used.
                            // The browser cookie is still cleared below.
                        }

                        break;
                    }
                }
            }

        } finally {
            ResponseCookie cookie = ResponseCookie
                    .from("portfolio_auth", "")
                    .httpOnly(true)
                    .secure(cookieSecure)
                    .sameSite(cookieSameSite)
                    .path("/")
                    .maxAge(Duration.ZERO)
                    .build();

            response.addHeader(
                    HttpHeaders.SET_COOKIE,
                    cookie.toString()
            );
        }

        activity.record(
                "ADMIN_LOGOUT",
                "administrator",
                null,
                Map.of()
        );
    }

    public record CsrfResponse(String token) {
    }
}
