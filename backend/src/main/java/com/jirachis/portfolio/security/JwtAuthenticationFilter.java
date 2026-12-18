
package com.jirachis.portfolio.security;

import com.jirachis.portfolio.admin.Administrator;
import com.jirachis.portfolio.admin.AdministratorRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AdministratorRepository administrators;
    private final TokenRevocationService tokenRevocationService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            AdministratorRepository administrators,
            TokenRevocationService tokenRevocationService
    ) {
        this.jwtService = jwtService;
        this.administrators = administrators;
        this.tokenRevocationService = tokenRevocationService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        findToken(request).ifPresent(this::authenticate);

        filterChain.doFilter(request, response);
    }

    private Optional<String> findToken(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }

        return Arrays.stream(request.getCookies())
                .filter(cookie -> "portfolio_auth".equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    private void authenticate(String token) {
        try {
            Claims claims = jwtService.parse(token);

            String tokenId = claims.getId();

            if (tokenId == null || tokenId.isBlank()) {
                SecurityContextHolder.clearContext();
                return;
            }

            if (tokenRevocationService.isRevoked(tokenId)) {
                SecurityContextHolder.clearContext();
                return;
            }

            administrators.findByEmailIgnoreCase(claims.getSubject())
                    .filter(Administrator::isEnabled)
                    .ifPresent(administrator -> {
                        var authentication = new UsernamePasswordAuthenticationToken(
                                administrator.getEmail(),
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_" + administrator.getRole().name()
                                        )
                                )
                        );

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    });

        } catch (JwtException exception) {
            SecurityContextHolder.clearContext();
        }
    }
}
