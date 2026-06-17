package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.domain.RefreshToken;
import com.epam.edp.demo.repository.RefreshTokenRepository;
import com.epam.edp.demo.security.JwtProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceImplTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtProperties jwtProperties;

    private RefreshTokenServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new RefreshTokenServiceImpl(refreshTokenRepository, jwtProperties);
    }

    // ── create() ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("create() persists a non-revoked token with correct userId and future expiry")
    void create_persistsToken() {
        long refreshMs = 604_800_000L; // 7 days
        when(jwtProperties.getRefreshExpirationMs()).thenReturn(refreshMs);
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        RefreshToken saved = new RefreshToken();
        saved.setToken("some-uuid");
        when(refreshTokenRepository.save(any())).thenReturn(saved);

        RefreshToken result = service.create("user-123");

        verify(refreshTokenRepository).save(captor.capture());
        RefreshToken persisted = captor.getValue();
        assertThat(persisted.getUserId()).isEqualTo("user-123");
        assertThat(persisted.isRevoked()).isFalse();
        assertThat(persisted.getToken()).isNotBlank();
        assertThat(persisted.getExpiresAt()).isAfter(Instant.now());
        assertThat(persisted.getCreatedAt()).isNotNull();
        assertThat(result).isSameAs(saved);
    }

    // ── verify() ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("verify() returns the token when it is valid, not revoked, and not expired")
    void verify_validToken_returnsToken() {
        RefreshToken rt = validToken("tok-1", "user-1");
        when(refreshTokenRepository.findByToken("tok-1")).thenReturn(Optional.of(rt));

        RefreshToken result = service.verify("tok-1");

        assertThat(result).isSameAs(rt);
    }

    @Test
    @DisplayName("verify() throws when token is not found")
    void verify_tokenNotFound_throws() {
        when(refreshTokenRepository.findByToken("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.verify("ghost"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not found");
    }

    @Test
    @DisplayName("verify() throws when token is revoked")
    void verify_revokedToken_throws() {
        RefreshToken rt = validToken("tok-2", "user-2");
        rt.setRevoked(true);
        when(refreshTokenRepository.findByToken("tok-2")).thenReturn(Optional.of(rt));

        assertThatThrownBy(() -> service.verify("tok-2"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("revoked");
    }

    @Test
    @DisplayName("verify() throws and deletes token when it has expired")
    void verify_expiredToken_throwsAndDeletes() {
        RefreshToken rt = validToken("tok-3", "user-3");
        rt.setExpiresAt(Instant.now().minusSeconds(1)); // already expired
        when(refreshTokenRepository.findByToken("tok-3")).thenReturn(Optional.of(rt));

        assertThatThrownBy(() -> service.verify("tok-3"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("expired");

        verify(refreshTokenRepository).delete(rt);
    }

    // ── revoke() ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("revoke() marks the token as revoked and saves it")
    void revoke_setsRevokedFlag() {
        RefreshToken rt = validToken("tok-4", "user-4");
        when(refreshTokenRepository.findByToken("tok-4")).thenReturn(Optional.of(rt));

        service.revoke("tok-4");

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        assertThat(captor.getValue().isRevoked()).isTrue();
    }

    @Test
    @DisplayName("revoke() is a no-op when token does not exist")
    void revoke_tokenMissing_noException() {
        when(refreshTokenRepository.findByToken("missing")).thenReturn(Optional.empty());

        service.revoke("missing"); // must not throw

        verify(refreshTokenRepository, never()).save(any());
    }

    // ── revokeAllForUser() ───────────────────────────────────────────────────

    @Test
    @DisplayName("revokeAllForUser() delegates to repository deleteByUserId")
    void revokeAllForUser_callsRepository() {
        service.revokeAllForUser("user-99");

        verify(refreshTokenRepository).deleteByUserId("user-99");
    }

    // ── helpers ─────────────────────────────────────────────────────────────

    private RefreshToken validToken(String token, String userId) {
        RefreshToken rt = new RefreshToken();
        rt.setToken(token);
        rt.setUserId(userId);
        rt.setRevoked(false);
        rt.setExpiresAt(Instant.now().plusSeconds(3600));
        rt.setCreatedAt(Instant.now());
        return rt;
    }
}

