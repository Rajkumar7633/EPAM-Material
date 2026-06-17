package com.ecommerce.model;

import java.util.Objects;

/**
 * Represents a user in the e-commerce platform.
 *
 * DESIGN PATTERN: Builder Pattern
 * - Provides flexible user object construction
 * - Ensures immutability for required fields (id)
 * - Validates user data before construction
 * - Supports optional user attributes
 *
 * OOP PRINCIPLES:
 * - Encapsulation: Private fields with controlled access via getters/setters
 * - Data Validation: Input validation in setters and builder
 * - Immutability: Final id field ensures user identity immutability
 *
 * SOLID PRINCIPLES:
 * - Single Responsibility: User class only represents user data and behavior
 * - Open/Closed: Can be extended via inheritance without modification
 *
 * SECURITY CONSIDERATIONS:
 * - Password field encapsulation (no direct access)
 * - Email validation for proper user communication
 * - Username uniqueness enforcement (handled by service layer)
 */
public class User {
    // FINAL FIELD: Ensures user ID immutability (identity cannot change)
    private final String id;

    // MUTABLE FIELDS: Can be updated after construction
    private String username;
    private String password;
    private String email;
    private String fullName;
    private String address;
    private String phoneNumber;
    private boolean isActive;

    /**
     * PRIVATE CONSTRUCTOR: Enforces Builder pattern usage
     * Only the Builder can create User instances, ensuring validation
     *
     * @param builder The Builder instance containing validated data
     */
    private User(Builder builder) {
        // ASSIGNMENT: Direct assignment from validated builder data
        this.id = builder.id;
        this.username = builder.username;
        this.password = builder.password;
        this.email = builder.email;
        this.fullName = builder.fullName;
        this.address = builder.address;
        this.phoneNumber = builder.phoneNumber;
        this.isActive = builder.isActive;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getAddress() {
        return address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean isActive() {
        return isActive;
    }

    // Setters with validation
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        this.username = username;
    }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        this.password = password;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be null or empty");
        }
        this.fullName = fullName;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", address='" + address + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    /**
     * Builder class for User (Builder Pattern)
     */
    public static class Builder {
        private final String id;
        private String username;
        private String password;
        private String email;
        private String fullName;
        private String address;
        private String phoneNumber;
        private boolean isActive;

        public Builder(String id) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("User ID cannot be null or empty");
            }
            this.id = id;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        public Builder isActive(boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        /**
         * Builds and validates the User
         * @return Constructed User object
         * @throws IllegalArgumentException if validation fails
         */
        public User build() {
            if (username == null || username.trim().isEmpty()) {
                throw new IllegalArgumentException("Username is required");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("Password is required");
            }
            if (email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("Email is required");
            }
            if (!email.contains("@")) {
                throw new IllegalArgumentException("Invalid email format");
            }
            if (fullName == null || fullName.trim().isEmpty()) {
                throw new IllegalArgumentException("Full name is required");
            }
            return new User(this);
        }
    }
}
