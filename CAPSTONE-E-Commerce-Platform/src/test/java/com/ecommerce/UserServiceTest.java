package com.ecommerce;

import com.ecommerce.model.User;
import com.ecommerce.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

/**
 * Unit tests for UserService
 */
public class UserServiceTest {

    private UserService userService;
    private User user1;
    private User user2;

    @BeforeEach
    public void setUp() {
        userService = new UserService();

        user1 = new User.Builder("USER-001")
                .username("john_doe")
                .password("password123")
                .email("john@example.com")
                .fullName("John Doe")
                .isActive(true)
                .build();

        user2 = new User.Builder("USER-002")
                .username("jane_smith")
                .password("securepass")
                .email("jane@example.com")
                .fullName("Jane Smith")
                .isActive(true)
                .build();
    }

    @Test
    public void testRegisterUser() {
        userService.registerUser(user1);
        assertEquals(1, userService.getUserCount());
        assertTrue(userService.userExists("USER-001"));
    }

    @Test
    public void testRegisterUserValidation() {
        // Test null user
        assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser(null);
        });

        // Test duplicate username
        userService.registerUser(user1);
        User duplicateUsername = new User.Builder("USER-003")
                .username("john_doe") // same username
                .password("different")
                .email("different@example.com")
                .fullName("Different User")
                .build();
        assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser(duplicateUsername);
        });

        // Test duplicate email
        User duplicateEmail = new User.Builder("USER-003")
                .username("different")
                .password("different")
                .email("john@example.com") // same email
                .fullName("Different User")
                .build();
        assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser(duplicateEmail);
        });
    }

    @Test
    public void testAuthenticateUser() {
        userService.registerUser(user1);

        // Successful authentication
        Optional<User> authenticated = userService.authenticateUser("john_doe", "password123");
        assertTrue(authenticated.isPresent());
        assertEquals(user1, authenticated.get());

        // Wrong password
        assertFalse(userService.authenticateUser("john_doe", "wrongpass").isPresent());

        // Wrong username
        assertFalse(userService.authenticateUser("nonexistent", "password123").isPresent());
    }

    @Test
    public void testGetUserById() {
        userService.registerUser(user1);
        Optional<User> found = userService.getUserById("USER-001");
        assertTrue(found.isPresent());
        assertEquals(user1, found.get());

        assertFalse(userService.getUserById("NON-EXISTENT").isPresent());
    }

    @Test
    public void testGetUserByUsername() {
        userService.registerUser(user1);
        Optional<User> found = userService.getUserByUsername("john_doe");
        assertTrue(found.isPresent());
        assertEquals(user1, found.get());

        assertFalse(userService.getUserByUsername("nonexistent").isPresent());
    }

    @Test
    public void testUpdateUser() {
        userService.registerUser(user1);

        User updated = new User.Builder("USER-001")
                .username("john_updated")
                .password("newpassword")
                .email("john_updated@example.com")
                .fullName("John Updated")
                .isActive(true)
                .build();

        User result = userService.updateUser("USER-001", updated);
        assertEquals("john_updated", result.getUsername());
        assertEquals("newpassword", result.getPassword());
        assertEquals("john_updated@example.com", result.getEmail());
    }

    @Test
    public void testDeleteUser() {
        userService.registerUser(user1);
        assertTrue(userService.deleteUser("USER-001"));
        assertFalse(userService.userExists("USER-001"));
        assertFalse(userService.deleteUser("NON-EXISTENT"));
    }

    @Test
    public void testGetActiveUsers() {
        User inactiveUser = new User.Builder("USER-003")
                .username("inactive")
                .password("pass")
                .email("inactive@example.com")
                .fullName("Inactive User")
                .isActive(false)
                .build();

        userService.registerUser(user1);
        userService.registerUser(user2);
        userService.registerUser(inactiveUser);

        List<User> allUsers = userService.getAllUsers();
        assertEquals(3, allUsers.size());

        List<User> activeUsers = userService.getActiveUsers();
        assertEquals(2, activeUsers.size());
        assertTrue(activeUsers.contains(user1));
        assertTrue(activeUsers.contains(user2));
    }

    @Test
    public void testUserExists() {
        userService.registerUser(user1);
        assertTrue(userService.userExists("USER-001"));
        assertFalse(userService.userExists("NON-EXISTENT"));
    }

    @Test
    public void testUsernameExists() {
        userService.registerUser(user1);
        assertTrue(userService.usernameExists("john_doe"));
        assertFalse(userService.usernameExists("nonexistent"));
    }
}
