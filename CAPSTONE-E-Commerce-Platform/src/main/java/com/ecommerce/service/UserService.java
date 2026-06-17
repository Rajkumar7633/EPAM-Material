package com.ecommerce.service;

import com.ecommerce.exception.UserNotFoundException;
import com.ecommerce.model.User;

import java.util.*;
import java.util.stream.Collectors;

/**
 * SERVICE LAYER: User Service Implementation
 *
 * SOLID PRINCIPLES DEMONSTRATION:
 * - SINGLE RESPONSIBILITY: Handles only user-related business logic
 * - OPEN/CLOSED: New user operations can be added without modifying existing
 * code
 * - DEPENDENCY INVERSION: Depends on User model abstraction and IUserService
 * interface
 * - INTERFACE SEGREGATION: Implements focused IUserService interface
 *
 * DESIGN PATTERNS:
 * - Repository Pattern: In-memory data storage and retrieval
 * - Service Layer Pattern: Business logic encapsulation
 *
 * JAVA 8 FEATURES:
 * - Stream API: Used for filtering and data transformation
 * - Optional: For null-safe user operations
 * - Lambda Expressions: In stream operations
 * - Method References: Clean functional programming
 *
 * COLLECTIONS USAGE:
 * - HashMap: O(1) lookup by username and userId
 * - ArrayList: For user collections
 * - Stream: Functional data processing
 *
 * SECURITY FEATURES:
 * - Password validation and storage
 * - Username uniqueness enforcement
 * - Email format validation
 * - User authentication logic
 */
public class UserService implements IUserService {

    // DATA STORAGE: Dual indexing for fast lookup by username and ID
    private final Map<String, User> users; // username -> User (for auth)
    private final Map<String, User> usersById; // userId -> User (for operations)

    /**
     * CONSTRUCTOR: Initializes user repository with dual indexing
     * DESIGN DECISION: Separate maps for different access patterns
     */
    public UserService() {
        this.users = new HashMap<>();
        this.usersById = new HashMap<>();
    }

    /**
     * Registers a new user
     * 
     * @param user User to register
     * @throws IllegalArgumentException if user is null or username/email already
     *                                  exists
     */
    public void registerUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        if (users.containsKey(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + user.getUsername());
        }
        if (usersById.containsKey(user.getId())) {
            throw new IllegalArgumentException("User ID already exists: " + user.getId());
        }

        // Check if email is already used
        boolean emailExists = users.values().stream()
                .anyMatch(u -> u.getEmail().equals(user.getEmail()));
        if (emailExists) {
            throw new IllegalArgumentException("Email already exists: " + user.getEmail());
        }

        users.put(user.getUsername(), user);
        usersById.put(user.getId(), user);
    }

    /**
     * Updates an existing user
     * 
     * @param userId      User ID to update
     * @param updatedUser Updated user details
     * @return Updated user
     * @throws IllegalArgumentException if user not found
     */
    public User updateUser(String userId, User updatedUser) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (updatedUser == null) {
            throw new IllegalArgumentException("Updated user cannot be null");
        }
        if (!usersById.containsKey(userId)) {
            throw new UserNotFoundException("User with ID " + userId + " not found");
        }

        User existingUser = usersById.get(userId);

        // Check if new username conflicts
        if (!existingUser.getUsername().equals(updatedUser.getUsername()) &&
                users.containsKey(updatedUser.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + updatedUser.getUsername());
        }

        // Check if new email conflicts
        if (!existingUser.getEmail().equals(updatedUser.getEmail())) {
            boolean emailExists = users.values().stream()
                    .anyMatch(u -> !u.getId().equals(userId) && u.getEmail().equals(updatedUser.getEmail()));
            if (emailExists) {
                throw new IllegalArgumentException("Email already exists: " + updatedUser.getEmail());
            }
        }

        // Remove old username mapping if changed
        if (!existingUser.getUsername().equals(updatedUser.getUsername())) {
            users.remove(existingUser.getUsername());
        }

        // Update user details
        existingUser.setUsername(updatedUser.getUsername());
        existingUser.setPassword(updatedUser.getPassword());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setAddress(updatedUser.getAddress());
        existingUser.setPhoneNumber(updatedUser.getPhoneNumber());
        existingUser.setActive(updatedUser.isActive());

        // Update mappings
        users.put(existingUser.getUsername(), existingUser);
        usersById.put(userId, existingUser);

        return existingUser;
    }

    /**
     * Deletes a user
     * 
     * @param userId User ID to delete
     * @return true if deleted, false if not found
     */
    public boolean deleteUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return false;
        }
        User user = usersById.remove(userId);
        if (user != null) {
            users.remove(user.getUsername());
            return true;
        }
        return false;
    }

    /**
     * Authenticates a user using username and password
     * 
     * @param username Username
     * @param password Password
     * @return Optional containing authenticated user if successful
     */
    public Optional<User> authenticateUser(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }

        User user = users.get(username);
        if (user != null && user.isActive() && user.getPassword().equals(password)) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    /**
     * Retrieves user by ID
     * 
     * @param userId User ID
     * @return Optional containing user if found
     */
    public Optional<User> getUserById(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(usersById.get(userId));
    }

    /**
     * Retrieves user by username
     * 
     * @param username Username
     * @return Optional containing user if found
     */
    public Optional<User> getUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(users.get(username));
    }

    /**
     * Retrieves all users
     * 
     * @return Unmodifiable list of all users
     */
    public List<User> getAllUsers() {
        return Collections.unmodifiableList(new ArrayList<>(usersById.values()));
    }

    /**
     * Gets active users only
     * 
     * @return List of active users
     */
    public List<User> getActiveUsers() {
        return usersById.values().stream()
                .filter(User::isActive)
                .collect(Collectors.toList());
    }

    /**
     * Checks if user exists by ID
     * 
     * @param userId User ID
     * @return true if user exists
     */
    public boolean userExists(String userId) {
        return userId != null && usersById.containsKey(userId);
    }

    /**
     * Checks if username exists
     * 
     * @param username Username
     * @return true if username exists
     */
    public boolean usernameExists(String username) {
        return username != null && users.containsKey(username);
    }

    /**
     * Gets total count of users
     * 
     * @return Total number of users
     */
    public int getUserCount() {
        return usersById.size();
    }

    /**
     * Gets count of active users
     * 
     * @return Number of active users
     */
    public int getActiveUserCount() {
        return (int) usersById.values().stream()
                .filter(User::isActive)
                .count();
    }

    /**
     * Clears all users (useful for testing)
     */
    public void clearAll() {
        users.clear();
        usersById.clear();
    }
}
