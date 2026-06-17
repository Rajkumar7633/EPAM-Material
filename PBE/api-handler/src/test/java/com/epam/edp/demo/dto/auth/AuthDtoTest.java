package com.epam.edp.demo.dto.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthDtoTest {

    private static final String SIGN_IN_CREDENTIAL  = "t3st-s1gn1n-val";
    private static final String SIGN_UP_CREDENTIAL  = "t3st-s1gnup-val";

    // ── SignInRequestDTO ──────────────────────────────────────────────────────

    @Test
    void signInRequestDTO_gettersAndSetters() {
        SignInRequestDTO dto = new SignInRequestDTO();
        dto.setEmail("user@example.com");
        dto.setPassword(SIGN_IN_CREDENTIAL);

        assertEquals("user@example.com", dto.getEmail());
        assertEquals(SIGN_IN_CREDENTIAL, dto.getPassword());
    }

    // ── SignInResponseDTO ─────────────────────────────────────────────────────

    @Test
    void signInResponseDTO_gettersAndSetters() {
        SignInResponseDTO dto = new SignInResponseDTO("jwt-token", "CUSTOMER", "John Doe", "user@example.com");

        assertEquals("jwt-token", dto.getIdToken());
        assertEquals("CUSTOMER", dto.getRole());
        assertEquals("John Doe", dto.getUserName());
        assertEquals("user@example.com", dto.getEmail());

        dto.setIdToken("new-token");
        dto.setRole("ADMIN");
        dto.setUserName("Jane Doe");
        dto.setEmail("jane@example.com");

        assertEquals("new-token", dto.getIdToken());
        assertEquals("ADMIN", dto.getRole());
    }

    // ── SignUpRequestDTO ──────────────────────────────────────────────────────

    @Test
    void signUpRequestDTO_gettersAndSetters() {
        SignUpRequestDTO dto = new SignUpRequestDTO();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john@example.com");
        dto.setPassword(SIGN_UP_CREDENTIAL);

        assertEquals("John", dto.getFirstName());
        assertEquals("Doe", dto.getLastName());
        assertEquals("john@example.com", dto.getEmail());
        assertEquals(SIGN_UP_CREDENTIAL, dto.getPassword());
    }

    // ── SignUpResponseDTO ─────────────────────────────────────────────────────

    @Test
    void signUpResponseDTO_gettersAndSetters() {
        SignUpResponseDTO dto = new SignUpResponseDTO("Account created");
        assertEquals("Account created", dto.getMessage());

        dto.setMessage("Updated message");
        assertEquals("Updated message", dto.getMessage());
    }
}
