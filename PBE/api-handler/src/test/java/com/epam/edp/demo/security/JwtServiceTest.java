package com.epam.edp.demo.security;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-minimum-32-characters-long!!";
    private static final long EXPIRATION_MS = 3_600_000L;

    private JwtService jwtService;
    private User testUser;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties();
        props.setSecret(SECRET);
        props.setExpirationMs(EXPIRATION_MS);
        props.setRefreshExpirationMs(604_800_000L);
        jwtService = new JwtService(props);

        testUser = new User("user@example.com", "hash", "John", "Doe", Role.CUSTOMER);
    }

    @Test
    void generateToken_returnsNonNullString() {
        String token = jwtService.generateToken(testUser);
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void generateToken_differentUsersProduceDifferentTokens() {
        User other = new User("other@example.com", "hash", "Jane", "Smith", Role.TRAVEL_AGENT);
        String token1 = jwtService.generateToken(testUser);
        String token2 = jwtService.generateToken(other);
        assertNotEquals(token1, token2);
    }

    @Test
    void parseSubjectUserId_returnsCorrectId() {
        String token = jwtService.generateToken(testUser);
        UUID parsedId = jwtService.parseSubjectUserId(token);
        assertEquals(UUID.fromString(testUser.getId()), parsedId);
    }

    @Test
    void parseRole_returnsCorrectRole() {
        String token = jwtService.generateToken(testUser);
        Role role = jwtService.parseRole(token);
        assertEquals(Role.CUSTOMER, role);
    }

    @Test
    void parseRole_travelAgent_returnsCorrectRole() {
        User agent = new User("agent@example.com", "hash", "Agent", "Smith", Role.TRAVEL_AGENT);
        String token = jwtService.generateToken(agent);
        assertEquals(Role.TRAVEL_AGENT, jwtService.parseRole(token));
    }

    @Test
    void isValid_validToken_returnsTrue() {
        String token = jwtService.generateToken(testUser);
        assertTrue(jwtService.isValid(token));
    }

    @Test
    void isValid_invalidToken_returnsFalse() {
        assertFalse(jwtService.isValid("not.a.valid.token"));
    }

    @Test
    void isValid_tamperedToken_returnsFalse() {
        String token = jwtService.generateToken(testUser);
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";
        assertFalse(jwtService.isValid(tampered));
    }

    @Test
    void isValid_expiredToken_returnsFalse() {
        JwtProperties props = new JwtProperties();
        props.setSecret(SECRET);
        props.setExpirationMs(-1000L);
        JwtService shortLivedService = new JwtService(props);

        String token = shortLivedService.generateToken(testUser);
        assertFalse(shortLivedService.isValid(token));
    }
}
