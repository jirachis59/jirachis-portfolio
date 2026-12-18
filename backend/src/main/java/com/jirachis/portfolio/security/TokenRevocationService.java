
package com.jirachis.portfolio.security;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;

@Service
public class TokenRevocationService {

    private final RevokedTokenRepository revokedTokens;

    public TokenRevocationService(RevokedTokenRepository revokedTokens) {
        this.revokedTokens = revokedTokens;
    }

    @Transactional
    public void revoke(String tokenId, Instant expiresAt) {
        if (tokenId == null || tokenId.isBlank()) {
            throw new IllegalArgumentException("Token ID must not be blank.");
        }

        Objects.requireNonNull(expiresAt, "Token expiration must not be null.");

        if (!expiresAt.isAfter(Instant.now())) {
            return;
        }

        if (!revokedTokens.existsById(tokenId)) {
            revokedTokens.save(
                new RevokedToken(tokenId, expiresAt, Instant.now())
            );
        }
    }

    @Transactional(readOnly = true)
    public boolean isRevoked(String tokenId) {
        if (tokenId == null || tokenId.isBlank()) {
            return true;
        }

        return revokedTokens.existsById(tokenId);
    }
}
