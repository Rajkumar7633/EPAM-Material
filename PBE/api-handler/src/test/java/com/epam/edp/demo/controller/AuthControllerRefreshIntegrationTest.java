package com.epam.edp.demo.controller;

import com.epam.edp.demo.config.LocalEmbeddedMongoInitializer;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.repository.RefreshTokenRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@code POST /auth/refresh}.
 *
 * <p>These tests start a full Spring context with an embedded MongoDB instance and cover:
 * <ul>
 *   <li>Happy path – valid refresh token returns new access + refresh tokens</li>
 *   <li>Token rotation – old refresh token is revoked after successful refresh</li>
 *   <li>Used-token reuse – a consumed token cannot be used a second time</li>
 *   <li>Revoked token – explicitly revoked token is rejected with 400</li>
 *   <li>Expired token – past-expiry token is rejected with 400</li>
 *   <li>Unknown token – token not in DB is rejected with 400</li>
 *   <li>Blank body – missing/blank refreshToken field fails validation with 400</li>
 * </ul>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = LocalEmbeddedMongoInitializer.class)
class AuthControllerRefreshIntegrationTest {

    private static final String SIGN_IN_URL = "/auth/sign-in";
    private static final String REFRESH_URL  = "/auth/refresh";
    private static final String TEST_EMAIL   = "refresh-test@example.com";
    private static final String TEST_PASS    = "Test1234!";

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;
    @Autowired RefreshTokenRepository refreshTokenRepository;
    @Autowired PasswordEncoder passwordEncoder;

    @BeforeEach
    void seedUser() {
        // Ensure a clean user exists before each test
        userRepository.findByEmailIgnoreCase(TEST_EMAIL)
                .ifPresent(u -> userRepository.delete(u));
        User user = new User(TEST_EMAIL,
                passwordEncoder.encode(TEST_PASS),
                "Refresh", "Tester", Role.CUSTOMER);
        userRepository.save(user);
    }

    @AfterEach
    void cleanUp() {
        userRepository.findByEmailIgnoreCase(TEST_EMAIL)
                .ifPresent(u -> {
                    refreshTokenRepository.deleteByUserId(u.getId());
                    userRepository.delete(u);
                });
    }

    // ── Happy path ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /auth/refresh with a valid refresh token returns 200 with new tokens")
    void refresh_validToken_returns200WithNewTokens() throws Exception {
        String refreshToken = signInAndGetRefreshToken();

        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody("refreshToken", refreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    // ── Token rotation ────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /auth/refresh rotates the token – old token is revoked after use")
    void refresh_tokenRotation_oldTokenIsRevoked() throws Exception {
        String oldRefreshToken = signInAndGetRefreshToken();

        // Consume the token once (happy path)
        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody("refreshToken", oldRefreshToken)))
                .andExpect(status().isOk());

        // Attempting to reuse the same token must fail
        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody("refreshToken", oldRefreshToken)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/refresh returns a NEW refresh token that is itself usable")
    void refresh_newRefreshTokenIsUsable() throws Exception {
        String firstRefreshToken = signInAndGetRefreshToken();

        // First refresh – get new tokens
        MvcResult result = mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody("refreshToken", firstRefreshToken)))
                .andExpect(status().isOk())
                .andReturn();

        Map<?, ?> body = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        String newRefreshToken = (String) body.get("refreshToken");
        assertThat(newRefreshToken).isNotEqualTo(firstRefreshToken);

        // Second refresh using the NEW token must also succeed
        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody("refreshToken", newRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    // ── Error cases ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /auth/refresh with a revoked token returns 400")
    void refresh_revokedToken_returns400() throws Exception {
        String refreshToken = signInAndGetRefreshToken();

        // Explicitly revoke it in the DB
        refreshTokenRepository.findByToken(refreshToken).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });

        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody("refreshToken", refreshToken)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/refresh with an expired token returns 400")
    void refresh_expiredToken_returns400() throws Exception {
        String refreshToken = signInAndGetRefreshToken();

        // Wind back expiry so the token is already past due
        refreshTokenRepository.findByToken(refreshToken).ifPresent(rt -> {
            rt.setExpiresAt(Instant.now().minusSeconds(1));
            refreshTokenRepository.save(rt);
        });

        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody("refreshToken", refreshToken)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/refresh with an unknown token returns 400")
    void refresh_unknownToken_returns400() throws Exception {
        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody("refreshToken", "completely-unknown-token")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/refresh with a blank refreshToken field returns 400 (validation)")
    void refresh_blankToken_returns400() throws Exception {
        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody("refreshToken", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/refresh with an empty JSON body returns 400 (validation)")
    void refresh_emptyBody_returns400() throws Exception {
        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private String signInAndGetRefreshToken() throws Exception {
        MvcResult result = mockMvc.perform(post(SIGN_IN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + TEST_EMAIL + "\","
                                + "\"password\":\"" + TEST_PASS + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Map<?, ?> body = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        return (String) body.get("refreshToken");
    }

    private String jsonBody(String key, String value) {
        return "{\"" + key + "\":\"" + value + "\"}";
    }
}




