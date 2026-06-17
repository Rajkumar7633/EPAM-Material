package com.smarttask.controller;

import com.smarttask.dto.ApiResponse;
import com.smarttask.dto.CreateUserRequest;
import com.smarttask.dto.UserResponse;
import com.smarttask.model.User;
import com.smarttask.model.UserType;
import com.smarttask.model.AdminUser;
import com.smarttask.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for User Management API.
 * Provides endpoints for CRUD operations and user filtering.
 * 
 * Base URL: /api/users
 */
@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Create a new user.
    * POST /api/users
    *
    * @return Created user
     */
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        log.info("Creating new user: name={}, type={}", request.getName(), request.getUserType());
        User user = userService.createUser(request.getName(), request.getUserType());
        UserResponse response = mapToResponse(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "User created successfully", response));
    }

    /**
     * Get user by ID.
     * GET /api/users/{userId}
     * 
     * @param userId User ID
     * @return User details
     */

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable String userId) {
        log.info("Fetching user with id: {}", userId);
        User user = userService.getUserById(userId);
        UserResponse response = mapToResponse(user);
        return ResponseEntity.ok(new ApiResponse<>(true, "User retrieved successfully", response));
    }

    /**
     * Get all users.
     * GET /api/users
     * 
     * @return List of all users
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        log.info("Fetching all users");
        List<User> users = userService.getAllUsers();
        List<UserResponse> responses = users.stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Users retrieved successfully", responses));
    }

    /**
     * Get users by type.
     * GET /api/users/type/{userType}
     * 
     * @param userType User type (ADMIN, REGULAR)
     * @return List of users with specified type
     */
    @GetMapping("/type/{userType}")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsersByType(
            @PathVariable UserType userType) {
        log.info("Fetching users by type: {}", userType);
        List<User> users = userService.getUsersByType(userType);
        List<UserResponse> responses = users.stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Users retrieved successfully", responses));
    }

    /**
     * Delete a user.
     * DELETE /api/users/{userId}
     * 
     * @param userId User ID
     * @return Success message
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Object>> deleteUser(@PathVariable String userId) {
        log.info("Deleting user: id={}", userId);
        userService.deleteUser(userId);
        return ResponseEntity.ok(new ApiResponse<>(true, "User deleted successfully", null));
    }

    /**
     * Check if user is admin.
     * GET /api/users/{userId}/is-admin
     * 
     * @param userId User ID
     * @return Boolean indicating if user is admin
     */
    @GetMapping("/{userId}/is-admin")
    public ResponseEntity<ApiResponse<Boolean>> isAdmin(@PathVariable String userId) {
        log.info("Checking if user is admin: {}", userId);
        boolean isAdmin = userService.isAdmin(userId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Admin check completed", isAdmin));
    }

    /**
     * Convert User entity to UserResponse DTO.
     */
    private UserResponse mapToResponse(User user) {
        UserType userType = user instanceof AdminUser ? UserType.ADMIN : UserType.REGULAR;
        return new UserResponse(
                user.getId(),
                user.getName(),
                userType
        );
    }
}
