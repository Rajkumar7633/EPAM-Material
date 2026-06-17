package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.exception.UnauthorizedException;
import com.epam.edp.demo.repository.TokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private TokenRepository tokenRepository;

    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AuthServiceImpl(tokenRepository);
    }

    @Test
    void validateToken_validToken_doesNotThrow() {
        when(tokenRepository.getUserId("validtoken")).thenReturn(Optional.of("user1"));

        assertDoesNotThrow(() -> service.validateToken("Bearer validtoken"));
    }

    @Test
    void validateToken_nullHeader_throwsUnauthorized() {
        assertThrows(UnauthorizedException.class, () -> service.validateToken(null));
        verifyNoInteractions(tokenRepository);
    }

    @Test
    void validateToken_missingBearerPrefix_throwsUnauthorized() {
        assertThrows(UnauthorizedException.class, () -> service.validateToken("invalidtoken"));
        verifyNoInteractions(tokenRepository);
    }

    @Test
    void validateToken_emptyToken_throwsUnauthorized() {
        when(tokenRepository.getUserId("")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> service.validateToken("Bearer "));
    }

    @Test
    void validateToken_expiredToken_throwsUnauthorized() {
        when(tokenRepository.getUserId("expiredtoken")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> service.validateToken("Bearer expiredtoken"));
    }
}
