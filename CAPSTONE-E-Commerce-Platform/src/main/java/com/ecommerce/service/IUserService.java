package com.ecommerce.service;

import com.ecommerce.model.User;

import java.util.List;
import java.util.Optional;

/**
 * SERVICE INTERFACE: User Service Contract
 *
 * SOLID PRINCIPLES DEMONSTRATION:
 * - DEPENDENCY INVERSION: High-level modules depend on abstractions, not concretions
 * - INTERFACE SEGREGATION: Focused interface with user-specific operations only
 *
 * DESIGN PATTERNS:
 * - INTERFACE PATTERN: Defines contract for user management operations
 *
 * This interface enables:
 * - Multiple implementations (in-memory, database, remote service)
 * - Better testability through dependency injection
 * - Loose coupling between service consumers and implementations
 */
public interface IUserService {

    // ===== CRUD OPERATIONS =====

    /**
     * Registers a new user
     * @param user The user to register
     * @throws IllegalArgumentException if user is null or invalid
     */
    void registerUser(User user);

    /**
     * Updates an existing user
     * @param userId The ID of the user to update
     * @param updatedUser The updated user data
     * @return The updated user
     * @throws IllegalArgumentException if parameters are invalid
     */
    User updateUser(String userId, User updatedUser);

    /**
     * Deletes a user
     * @param userId The ID of the user to delete
     * @return true if user was deleted, false if not found
     */
    boolean deleteUser(String userId);

    // ===== AUTHENTICATION =====

    /**
     * Authenticates a user with username and password
     * @param username The username
     * @param password The password
     * @return Optional containing the authenticated user if successful
     */
    Optional<User> authenticateUser(String username, String password);

    // ===== QUERY OPERATIONS =====

    /**
     * Retrieves a user by ID
     * @param userId The user ID
     * @return Optional containing the user if found
     */
    Optional<User> getUserById(String userId);

    /**
     * Retrieves a user by username
     * @param username The username
     * @return Optional containing the user if found
     */
    Optional<User> getUserByUsername(String username);

    /**
     * Retrieves all users
     * @return List of all users
     */
    List<User> getAllUsers();

    /**
     * Retrieves all active users
     * @return List of active users
     */
    List<User> getActiveUsers();

    // ===== UTILITY OPERATIONS =====

    /**
     * Checks if a user exists by ID
     * @param userId The user ID to check
     * @return true if user exists, false otherwise
     */
    boolean userExists(String userId);

    /**
     * Checks if a username is already taken
     * @param username The username to check
     * @return true if username exists, false otherwise
     */
    boolean usernameExists(String username);

    /**
     * Gets the total number of users
     * @return Total user count
     */
    int getUserCount();

    /**
     * Gets the number of active users
     * @return Active user count
     */
    int getActiveUserCount();

    /**
     * Clears all users
     */
    void clearAll();
}