
package com.jirachis.portfolio.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenRevocationServiceTest {

    @Mock
    private RevokedTokenRepository revokedTokens;

    private TokenRevocationService service;

    @BeforeEach
    void setUp() {
        service = new TokenRevocationService(revokedTokens);
    }

    @Test
    void savesValidTokenForRevocation() {
        String tokenId = "token-123";
        Instant expiresAt = Instant.now().plusSeconds(600);

        when(revokedTokens.existsById(tokenId)).thenReturn(false);

        service.revoke(tokenId, expiresAt);

        verify(revokedTokens).save(any(RevokedToken.class));
    }

    @Test
    void doesNotSaveAlreadyRevokedToken() {
        String tokenId = "token-123";
        Instant expiresAt = Instant.now().plusSeconds(600);

        when(revokedTokens.existsById(tokenId)).thenReturn(true);

        service.revoke(tokenId, expiresAt);

        verify(revokedTokens, never()).save(any(RevokedToken.class));
    }

    @Test
    void doesNotSaveExpiredToken() {
        String tokenId = "expired-token";
        Instant expiresAt = Instant.now().minusSeconds(60);

        service.revoke(tokenId, expiresAt);

        verify(revokedTokens, never()).save(any(RevokedToken.class));
        verify(revokedTokens, never()).existsById(tokenId);
    }

    @Test
    void rejectsBlankTokenId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.revoke(" ", Instant.now().plusSeconds(600))
        );
    }

    @Test
    void rejectsNullExpiration() {
        assertThrows(
                NullPointerException.class,
                () -> service.revoke("token-123", null)
        );
    }

    @Test
    void propagatesDatabaseFailureWhileCheckingExistingRevocation() {
        when(revokedTokens.existsById("token-123"))
                .thenThrow(new DataAccessResourceFailureException(
                        "Simulated revocation-store outage."
                ));

        assertThrows(
                DataAccessResourceFailureException.class,
                () -> service.revoke(
                        "token-123",
                        Instant.now().plusSeconds(600)
                )
        );

        verify(revokedTokens, never()).save(any(RevokedToken.class));
    }

    @Test
    void propagatesDatabaseFailureWhileSavingRevocation() {
        when(revokedTokens.existsById("token-123")).thenReturn(false);
        when(revokedTokens.save(any(RevokedToken.class)))
                .thenThrow(new DataAccessResourceFailureException(
                        "Simulated revocation-store outage."
                ));

        assertThrows(
                DataAccessResourceFailureException.class,
                () -> service.revoke(
                        "token-123",
                        Instant.now().plusSeconds(600)
                )
        );
    }

    @Test
    void returnsTrueWhenTokenIsRevoked() {
        when(revokedTokens.existsById("token-123")).thenReturn(true);

        assertTrue(service.isRevoked("token-123"));
    }

    @Test
    void returnsFalseWhenTokenIsNotRevoked() {
        when(revokedTokens.existsById("token-123")).thenReturn(false);

        assertFalse(service.isRevoked("token-123"));
    }

    @Test
    void treatsMissingTokenIdAsRevoked() {
        assertTrue(service.isRevoked(null));
        assertTrue(service.isRevoked(""));
        assertTrue(service.isRevoked("   "));

        verify(revokedTokens, never()).existsById(any());
    }
}
