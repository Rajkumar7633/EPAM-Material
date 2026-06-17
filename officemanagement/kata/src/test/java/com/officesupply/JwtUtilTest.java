package com.officesupply;

import com.officesupply.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "office-supply-management-epam-secret-key-2024-very-long-and-secure");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 36000000L);
    }

    @Test
    public void testGenerateToken_ReturnsValidJwt() {
        String token = jwtUtil.generateToken("test@example.com", "EMPLOYEE");

        assertNotNull(token);
        assertTrue(token.contains(".")); // JWT has 3 dot-separated parts
    }

    @Test
    public void testExtractEmail_ReturnsCorrectEmail() {
        String token = jwtUtil.generateToken("admin@company.com", "ADMIN");

        assertEquals("admin@company.com", jwtUtil.extractEmail(token));
    }

    @Test
    public void testExtractRole_ReturnsCorrectRole() {
        String token = jwtUtil.generateToken("emp@company.com", "EMPLOYEE");

        assertEquals("EMPLOYEE", jwtUtil.extractRole(token));
    }

    @Test
    public void testValidateToken_ValidToken_ReturnsTrue() {
        String token = jwtUtil.generateToken("user@test.com", "EMPLOYEE");

        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    public void testValidateToken_InvalidToken_ReturnsFalse() {
        assertFalse(jwtUtil.validateToken("invalid.token.value"));
    }
}
