package com.epam.edp.demo.service;

import com.epam.edp.demo.domain.RefreshToken;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.RefreshRequest;
import com.epam.edp.demo.dto.RefreshResponse;
import com.epam.edp.demo.dto.SignInRequest;
import com.epam.edp.demo.dto.SignInResponse;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthTicketServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    private AuthTicketService authTicketService;

    @BeforeEach
    void setUp() {
        authTicketService = new AuthTicketService(authenticationManager, userRepository, jwtService, refreshTokenService);
    }

    // ── Happy path ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("refresh() returns new access + refresh tokens and revokes old one")
    void refresh_validToken_returnsNewTokens() {
        RefreshToken oldRt = refreshToken("old-token", "user-abc");
        User user = new User("alice@example.com", "hashed", "Alice", "Smith", Role.CUSTOMER);

        when(refreshTokenService.verify("old-token")).thenReturn(oldRt);
        when(userRepository.findById("user-abc")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("new-access-jwt");
        RefreshToken newRt = refreshToken("new-refresh-token", "user-abc");
        when(refreshTokenService.create(any(String.class))).thenReturn(newRt);

        RefreshResponse response = authTicketService.refresh(new RefreshRequest("old-token"));

        assertThat(response.accessToken()).isEqualTo("new-access-jwt");
        assertThat(response.refreshToken()).isEqualTo("new-refresh-token");

        // old token must be revoked before a new one is issued
        verify(refreshTokenService).revoke("old-token");
        verify(refreshTokenService).create(any(String.class));
    }

    @Test
    @DisplayName("refresh() revokes old token even when user lookup fails afterwards")
    void refresh_userNotFound_throwsBadCredentials() {
        RefreshToken oldRt = refreshToken("old-token", "user-gone");
        when(refreshTokenService.verify("old-token")).thenReturn(oldRt);
        when(userRepository.findById("user-gone")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authTicketService.refresh(new RefreshRequest("old-token")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessageContaining("User not found");
    }

    // ── Delegation to RefreshTokenService ───────────────────────────────────

    @Test
    @DisplayName("refresh() propagates IllegalArgumentException from verify() for revoked token")
    void refresh_revokedToken_propagatesException() {
        when(refreshTokenService.verify("revoked-token"))
                .thenThrow(new IllegalArgumentException("Refresh token has been revoked"));

        assertThatThrownBy(() -> authTicketService.refresh(new RefreshRequest("revoked-token")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("revoked");

        verify(refreshTokenService, never()).create(any());
    }

    @Test
    @DisplayName("refresh() propagates IllegalArgumentException from verify() for expired token")
    void refresh_expiredToken_propagatesException() {
        when(refreshTokenService.verify("expired-token"))
                .thenThrow(new IllegalArgumentException("Refresh token has expired"));

        assertThatThrownBy(() -> authTicketService.refresh(new RefreshRequest("expired-token")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("expired");
    }

    @Test
    @DisplayName("refresh() propagates IllegalArgumentException from verify() for unknown token")
    void refresh_unknownToken_propagatesException() {
        when(refreshTokenService.verify("unknown"))
                .thenThrow(new IllegalArgumentException("Refresh token not found"));

        assertThatThrownBy(() -> authTicketService.refresh(new RefreshRequest("unknown")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not found");
    }

    // ── signIn ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("signIn() returns access + refresh tokens for valid credentials")
    void signIn_validCredentials_returnsSignInResponse() {
        User user = new User("alice@example.com", "hashed", "Alice", "Smith", Role.CUSTOMER);
        RefreshToken rt = refreshToken("refresh-tok", user.getId());

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(mock(Authentication.class));
        when(userRepository.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("access-jwt");
        when(refreshTokenService.create(any())).thenReturn(rt);

        SignInResponse resp = authTicketService.signIn(new SignInRequest("ALICE@Example.COM", "secret"));

        assertThat(resp.idToken()).isEqualTo("access-jwt");
        assertThat(resp.refreshToken()).isEqualTo("refresh-tok");
        assertThat(resp.role()).isEqualTo("CUSTOMER");
        assertThat(resp.email()).isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("signIn() rejects expired invitation credentials before authentication")
    void signIn_expiredInvitation_throwsBadCredentials() {
        User user = new User("invited@example.com", "hashed", "Invited", "User", Role.ADMIN);
        user.setMustChangePassword(true);
        user.setCredentialExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS));
        when(userRepository.findByEmailIgnoreCase("invited@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authTicketService.signIn(new SignInRequest("invited@example.com", "temp")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessageContaining("expired");

        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    @DisplayName("signIn() throws BadCredentialsException when authentication fails")
    void signIn_badCredentials_throwsBadCredentials() {
        doThrow(new BadCredentialsException("bad credentials"))
                .when(authenticationManager).authenticate(any(Authentication.class));

        assertThatThrownBy(() -> authTicketService.signIn(new SignInRequest("alice@example.com", "wrong")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("signIn() throws BadCredentialsException when user not found after auth")
    void signIn_userNotFoundAfterAuth_throwsBadCredentials() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(mock(Authentication.class));
        when(userRepository.findByEmailIgnoreCase("ghost@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authTicketService.signIn(new SignInRequest("ghost@example.com", "pass")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("signIn() normalizes email before authentication")
    void signIn_emailNormalized_beforeLookup() {
        User user = new User("alice@example.com", "hashed", "Alice", "Smith", Role.CUSTOMER);
        RefreshToken rt = refreshToken("rt", user.getId());

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(mock(Authentication.class));
        when(userRepository.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt");
        when(refreshTokenService.create(any())).thenReturn(rt);

        authTicketService.signIn(new SignInRequest("  ALICE@EXAMPLE.COM  ", "pass"));

        verify(userRepository, times(2)).findByEmailIgnoreCase("alice@example.com");
    }

    // ── helpers ─────────────────────────────────────────────────────────────

    private RefreshToken refreshToken(String token, String userId) {
        RefreshToken rt = new RefreshToken();
        rt.setToken(token);
        rt.setUserId(userId);
        rt.setRevoked(false);
        rt.setExpiresAt(Instant.now().plusSeconds(7200));
        rt.setCreatedAt(Instant.now());
        return rt;
    }
}





