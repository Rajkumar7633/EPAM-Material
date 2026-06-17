package com.ecommerce.factory;

import java.util.UUID;

import com.ecommerce.model.User;

/**
 * Factory class for creating User objects.
 * Implements Factory Pattern with Builder Pattern integration.
 * Demonstrates SRP, OCP, DIP principles.
 *
 * USAGE EXAMPLES:
 * - User user = UserFactory.createUser("john_doe", "password123", "john@example.com", "John Doe");
 * - User inactiveUser = UserFactory.createInactiveUser("jane_doe", "pass456", "jane@example.com", "Jane Doe");
 * - User customUser = UserFactory.createUserWithId("USER-123", "bob", "pass789", "bob@example.com", "Bob Smith");
 */
public class UserFactory {
    
    /**
     * Creates a user with auto-generated ID.
     * @param username Username
     * @param password Password
     * @param email Email address
     * @param fullName Full name
     * @return Created user
     */
    public static User createUser(String username, String password, String email, String fullName) {
        return new User.Builder(generateUserId())
                .username(username)
                .password(password)
                .email(email)
                .fullName(fullName)
                .isActive(true)
                .build();
    }

    /**
     * Creates a user with additional details.
     * @param username Username
     * @param password Password
     * @param email Email address
     * @param fullName Full name
     * @param address Address
     * @param phoneNumber Phone number
     * @return Created user
     */
    public static User createUser(String username, String password, String email, 
                                 String fullName, String address, String phoneNumber) {
        return new User.Builder(generateUserId())
                .username(username)
                .password(password)
                .email(email)
                .fullName(fullName)
                .address(address)
                .phoneNumber(phoneNumber)
                .isActive(true)
                .build();
    }

    /**
     * Creates a user with specified ID.
     * @param id User ID
     * @param username Username
     * @param password Password
     * @param email Email address
     * @param fullName Full name
     * @return Created user
     */
    public static User createUserWithId(String id, String username, String password, 
                                       String email, String fullName) {
        return new User.Builder(id)
                .username(username)
                .password(password)
                .email(email)
                .fullName(fullName)
                .isActive(true)
                .build();
    }

    /**
     * Creates an inactive user.
     * @param username Username
     * @param password Password
     * @param email Email address
     * @param fullName Full name
     * @return Created inactive user
     */
    public static User createInactiveUser(String username, String password, 
                                         String email, String fullName) {
        return new User.Builder(generateUserId())
                .username(username)
                .password(password)
                .email(email)
                .fullName(fullName)
                .isActive(false)
                .build();
    }

    /**
     * Generates a unique user ID.
     * @return Generated user ID
     */
    private static String generateUserId() {
        return "USER-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
