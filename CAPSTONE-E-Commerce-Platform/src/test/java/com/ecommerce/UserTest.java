package com.ecommerce;

import com.ecommerce.model.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for User model
 */
public class UserTest {

    @Test
    public void testUserBuilder() {
        User user = new User.Builder("USER-001")
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .address("123 Test St")
                .phoneNumber("555-0123")
                .isActive(true)
                .build();

        assertEquals("USER-001", user.getId());
        assertEquals("testuser", user.getUsername());
        assertEquals("password123", user.getPassword());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("Test User", user.getFullName());
        assertEquals("123 Test St", user.getAddress());
        assertEquals("555-0123", user.getPhoneNumber());
        assertTrue(user.isActive());
    }

    @Test
    public void testUserBuilderValidation() {
        // Test null ID
        assertThrows(IllegalArgumentException.class, () -> {
            new User.Builder(null);
        });

        // Test build without required fields
        assertThrows(IllegalArgumentException.class, () -> {
            new User.Builder("USER-001").build();
        });

        // Test invalid email
        assertThrows(IllegalArgumentException.class, () -> {
            new User.Builder("USER-001")
                    .username("test")
                    .password("pass")
                    .email("invalid-email")
                    .fullName("Test")
                    .build();
        });
    }

    @Test
    public void testSettersValidation() {
        User user = new User.Builder("USER-001")
                .username("test")
                .password("pass")
                .email("test@example.com")
                .fullName("Test")
                .isActive(true)
                .build();

        // Test null username
        assertThrows(IllegalArgumentException.class, () -> {
            user.setUsername(null);
        });

        // Test invalid email
        assertThrows(IllegalArgumentException.class, () -> {
            user.setEmail("not-an-email");
        });
    }

    @Test
    public void testEqualsAndHashCode() {
        User user1 = new User.Builder("USER-001")
                .username("test")
                .password("pass")
                .email("test@example.com")
                .fullName("Test")
                .build();

        User user2 = new User.Builder("USER-001")
                .username("different")
                .password("different")
                .email("different@example.com")
                .fullName("Different")
                .build();

        User user3 = new User.Builder("USER-002")
                .username("test")
                .password("pass")
                .email("test@example.com")
                .fullName("Test")
                .build();

        assertEquals(user1, user2); // Same ID
        assertNotEquals(user1, user3); // Different ID
        assertEquals(user1.hashCode(), user2.hashCode());
    }
}
