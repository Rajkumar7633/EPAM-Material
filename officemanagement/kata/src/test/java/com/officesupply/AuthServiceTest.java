package com.officesupply;

import com.officesupply.models.User;
import com.officesupply.repositories.UserRepository;
import com.officesupply.security.JwtUtil;
import com.officesupply.services.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testAuthenticate_ValidCredentials_ReturnsToken() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setRole("EMPLOYEE");

        when(userRepository.findByEmail("test@example.com")).thenReturn(user);
        when(passwordEncoder.matches("rawPassword", "encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("test@example.com", "EMPLOYEE")).thenReturn("jwt-token-value");

        String token = authService.authenticate("test@example.com", "rawPassword");

        assertNotNull(token);
        assertEquals("jwt-token-value", token);
        verify(jwtUtil).generateToken("test@example.com", "EMPLOYEE");
    }

    @Test
    public void testAuthenticate_InvalidCredentials_ThrowsException() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(null);

        assertThrows(RuntimeException.class, () ->
                authService.authenticate("test@example.com", "rawPassword"));
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    public void testAuthenticate_WrongPassword_ThrowsException() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail("test@example.com")).thenReturn(user);
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        assertThrows(RuntimeException.class, () ->
                authService.authenticate("test@example.com", "wrongPassword"));
    }
}
