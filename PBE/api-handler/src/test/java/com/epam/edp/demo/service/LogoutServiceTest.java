package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.MeResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogoutServiceTest {

    @Mock
    private CurrentUserService currentUserService;
    @Mock
    private RefreshTokenService refreshTokenService;

    private LogoutService logoutService;

    @BeforeEach
    void setUp() {
        logoutService = new LogoutService(currentUserService, refreshTokenService);
    }

    @Test
    void logout_revokesAllTokensForCurrentUser() {
        UUID userId = UUID.randomUUID();
        MeResponse meResponse = new MeResponse(userId, "alice@test.com", "Alice Smith", "CUSTOMER", false);
        when(currentUserService.currentProfile()).thenReturn(meResponse);

        logoutService.logout();

        verify(refreshTokenService).revokeAllForUser(userId.toString());
    }

    @Test
    void logout_propagatesExceptionFromCurrentProfile() {
        when(currentUserService.currentProfile())
                .thenThrow(new IllegalStateException("Unauthenticated"));

        assertThatThrownBy(() -> logoutService.logout())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unauthenticated");
        verify(refreshTokenService, never()).revokeAllForUser(any());
    }
}
