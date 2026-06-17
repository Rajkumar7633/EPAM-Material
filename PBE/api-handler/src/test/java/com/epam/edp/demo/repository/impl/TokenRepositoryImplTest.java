package com.epam.edp.demo.repository.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TokenRepositoryImplTest {

    private TokenRepositoryImpl tokenRepository;

    @BeforeEach
    void setUp() {
        tokenRepository = new TokenRepositoryImpl();
    }

    @Test
    void store_andGetUserId_returnsUserId() {
        tokenRepository.store("token-abc", "user-123");
        Optional<String> result = tokenRepository.getUserId("token-abc");
        assertTrue(result.isPresent());
        assertEquals("user-123", result.get());
    }

    @Test
    void getUserId_unknownToken_returnsEmpty() {
        Optional<String> result = tokenRepository.getUserId("non-existing-token");
        assertFalse(result.isPresent());
    }

    @Test
    void remove_existingToken_tokenNoLongerExists() {
        tokenRepository.store("token-to-remove", "user-456");
        tokenRepository.remove("token-to-remove");
        assertFalse(tokenRepository.getUserId("token-to-remove").isPresent());
    }

    @Test
    void remove_nonExistingToken_doesNotThrow() {
        assertDoesNotThrow(() -> tokenRepository.remove("non-existing-token"));
    }

    @Test
    void store_multipleTokens_allRetrievable() {
        tokenRepository.store("token-1", "user-1");
        tokenRepository.store("token-2", "user-2");
        assertEquals("user-1", tokenRepository.getUserId("token-1").orElse(null));
        assertEquals("user-2", tokenRepository.getUserId("token-2").orElse(null));
    }
}
