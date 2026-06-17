package com.officesupply;

import com.officesupply.agents.AuditAgent;
import com.officesupply.agents.UserAgent;
import com.officesupply.models.User;
import com.officesupply.repositories.UserRepository;
import com.officesupply.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("UserAgent (Auth Agent) Tests")
public class UserAgentTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;
    @Mock private AuditAgent auditAgent;

    private UserAgent userAgent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userAgent = new UserAgent(userRepository, passwordEncoder, jwtUtil, auditAgent);
        doNothing().when(auditAgent).logAction(anyString(), anyString(), anyString());
    }

    // ========== LOGIN TESTS ==========

    @Test
    @DisplayName("Login: valid credentials returns JWT token")
    void testAuthenticate_ValidCredentials_ReturnsToken() {
        User user = new User();
        user.setEmail("raj@gmail.com");
        user.setPassword("encodedPass");
        user.setRole("EMPLOYEE");

        when(userRepository.findByEmail("raj@gmail.com")).thenReturn(user);
        when(passwordEncoder.matches("123456", "encodedPass")).thenReturn(true);
        when(jwtUtil.generateToken("raj@gmail.com", "EMPLOYEE")).thenReturn("jwt-token-123");

        String token = userAgent.authenticate("raj@gmail.com", "123456");

        assertEquals("jwt-token-123", token);
        verify(auditAgent).logAction("LOGIN_SUCCESS", "raj@gmail.com", "Role: EMPLOYEE");
    }

    @Test
    @DisplayName("Login: invalid email throws exception")
    void testAuthenticate_InvalidEmail_ThrowsException() {
        when(userRepository.findByEmail("unknown@gmail.com")).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userAgent.authenticate("unknown@gmail.com", "123456"));

        assertEquals("Invalid credentials", ex.getMessage());
        verify(auditAgent).logAction("LOGIN_FAILED", "unknown@gmail.com", "Invalid credentials");
    }

    @Test
    @DisplayName("Login: wrong password throws exception")
    void testAuthenticate_WrongPassword_ThrowsException() {
        User user = new User();
        user.setEmail("raj@gmail.com");
        user.setPassword("encodedPass");

        when(userRepository.findByEmail("raj@gmail.com")).thenReturn(user);
        when(passwordEncoder.matches("wrongpass", "encodedPass")).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> userAgent.authenticate("raj@gmail.com", "wrongpass"));
        verify(auditAgent).logAction("LOGIN_FAILED", "raj@gmail.com", "Invalid credentials");
    }

    // ========== SIGNUP TESTS ==========

    @Test
    @DisplayName("Signup: valid employee registration")
    void testSignup_ValidEmployee_Success() {
        when(userRepository.findByEmail("newuser@gmail.com")).thenReturn(null);
        when(passwordEncoder.encode("123456")).thenReturn("encoded123456");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        User result = userAgent.signup("newuser@gmail.com", "123456", "EMPLOYEE");

        assertNotNull(result);
        assertEquals("newuser@gmail.com", result.getEmail());
        assertEquals("EMPLOYEE", result.getRole());
        assertEquals("encoded123456", result.getPassword());
        verify(auditAgent).logAction("USER_REGISTERED", "newuser@gmail.com", "Role: EMPLOYEE");
    }

    @Test
    @DisplayName("Signup: valid admin registration")
    void testSignup_ValidAdmin_Success() {
        when(userRepository.findByEmail("admin@gmail.com")).thenReturn(null);
        when(passwordEncoder.encode("admin123")).thenReturn("encodedAdmin123");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(2L);
            return u;
        });

        User result = userAgent.signup("admin@gmail.com", "admin123", "ADMIN");

        assertNotNull(result);
        assertEquals("ADMIN", result.getRole());
    }

    @Test
    @DisplayName("Signup: null role defaults to EMPLOYEE")
    void testSignup_NullRole_DefaultsToEmployee() {
        when(userRepository.findByEmail("test@gmail.com")).thenReturn(null);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userAgent.signup("test@gmail.com", "123456", null);

        assertEquals("EMPLOYEE", result.getRole());
    }

    @Test
    @DisplayName("Signup: duplicate email throws exception")
    void testSignup_DuplicateEmail_ThrowsException() {
        User existing = new User();
        existing.setEmail("existing@gmail.com");
        when(userRepository.findByEmail("existing@gmail.com")).thenReturn(existing);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userAgent.signup("existing@gmail.com", "123456", "EMPLOYEE"));

        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    @DisplayName("Signup: blank email throws IllegalArgumentException")
    void testSignup_BlankEmail_ThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> userAgent.signup("", "123456", "EMPLOYEE"));
    }

    @Test
    @DisplayName("Signup: null email throws IllegalArgumentException")
    void testSignup_NullEmail_ThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> userAgent.signup(null, "123456", "EMPLOYEE"));
    }

    @Test
    @DisplayName("Signup: short password throws IllegalArgumentException")
    void testSignup_ShortPassword_ThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> userAgent.signup("raj@gmail.com", "123", "EMPLOYEE"));
    }

    @Test
    @DisplayName("Signup: null password throws IllegalArgumentException")
    void testSignup_NullPassword_ThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> userAgent.signup("raj@gmail.com", null, "EMPLOYEE"));
    }

    // ========== ROLE VERIFICATION TESTS ==========

    @Test
    @DisplayName("getRole: returns correct role for existing user")
    void testGetRole_ExistingUser_ReturnsRole() {
        User user = new User();
        user.setEmail("raj@gmail.com");
        user.setRole("EMPLOYEE");
        when(userRepository.findByEmail("raj@gmail.com")).thenReturn(user);

        assertEquals("EMPLOYEE", userAgent.getRole("raj@gmail.com"));
    }

    @Test
    @DisplayName("getRole: returns null for non-existing user")
    void testGetRole_NonExistingUser_ReturnsNull() {
        when(userRepository.findByEmail("ghost@gmail.com")).thenReturn(null);

        assertNull(userAgent.getRole("ghost@gmail.com"));
    }

    @Test
    @DisplayName("isAdmin: returns true for admin user")
    void testIsAdmin_AdminUser_ReturnsTrue() {
        User user = new User();
        user.setEmail("admin@gmail.com");
        user.setRole("ADMIN");
        when(userRepository.findByEmail("admin@gmail.com")).thenReturn(user);

        assertTrue(userAgent.isAdmin("admin@gmail.com"));
    }

    @Test
    @DisplayName("isAdmin: returns false for employee user")
    void testIsAdmin_EmployeeUser_ReturnsFalse() {
        User user = new User();
        user.setEmail("emp@gmail.com");
        user.setRole("EMPLOYEE");
        when(userRepository.findByEmail("emp@gmail.com")).thenReturn(user);

        assertFalse(userAgent.isAdmin("emp@gmail.com"));
    }

    @Test
    @DisplayName("isEmployee: returns true for employee user")
    void testIsEmployee_EmployeeUser_ReturnsTrue() {
        User user = new User();
        user.setEmail("emp@gmail.com");
        user.setRole("EMPLOYEE");
        when(userRepository.findByEmail("emp@gmail.com")).thenReturn(user);

        assertTrue(userAgent.isEmployee("emp@gmail.com"));
    }

    @Test
    @DisplayName("isEmployee: returns false for admin user")
    void testIsEmployee_AdminUser_ReturnsFalse() {
        User user = new User();
        user.setEmail("admin@gmail.com");
        user.setRole("ADMIN");
        when(userRepository.findByEmail("admin@gmail.com")).thenReturn(user);

        assertFalse(userAgent.isEmployee("admin@gmail.com"));
    }
}
