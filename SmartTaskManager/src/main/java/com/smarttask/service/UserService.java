package com.smarttask.service;

import com.smarttask.exception.InvalidOperationException;
import com.smarttask.model.AdminUser;
import com.smarttask.model.RegularUser;
import com.smarttask.model.User;
import com.smarttask.model.UserType;
import com.smarttask.model.AdminUser;
import com.smarttask.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing users.
 * Provides CRUD operations for users with different types (Admin, Regular).
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Create a new user.
     */
    public User createUser(String name, UserType userType) {
        User user = createUserByType(name, userType);
        return userRepository.save(user);
    }

    /**
     * Create user based on type.
     */
    private User createUserByType(String name, UserType userType) {
        String id = UUID.randomUUID().toString();
        switch (userType) {
            case ADMIN:
                return new AdminUser(id, name);
            case REGULAR:
                return new RegularUser(id, name);
            default:
                throw new InvalidOperationException("Unsupported user type: " + userType);
        }
    }

    /**
     * Get user by ID or throw exception if not found.
     */
    public User getUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new InvalidOperationException("User not found: " + userId));
    }

    /**
     * Find user by ID (Optional).
     */
    public Optional<User> findUserById(String userId) {
        return userRepository.findById(userId);
    }

    /**
     * Get all users.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get users by type.
     */
    public List<User> getUsersByType(UserType userType) {
        return userRepository.findAll().stream()
                .filter(user -> {
                    if (userType == UserType.ADMIN) {
                        return user instanceof AdminUser;
                    } else {
                        return user instanceof RegularUser;
                    }
                })
                .toList();
    }

    /**
     * Delete a user.
     */
    public void deleteUser(String userId) {
        User user = getUserById(userId);
        userRepository.delete(user);
    }

    /**
     * Check if user is admin.
     */
    public boolean isAdmin(String userId) {
        return findUserById(userId)
                .map(user -> user instanceof AdminUser)
                .orElse(false);
    }
}
