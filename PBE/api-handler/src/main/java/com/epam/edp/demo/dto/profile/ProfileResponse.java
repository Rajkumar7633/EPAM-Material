package com.epam.edp.demo.dto.profile;

public record ProfileResponse(
        String userId,
        String firstName,
        String lastName,
        String email,
        String role,
        String photoUrl,
        boolean mustChangePassword,
        boolean hasLocalPassword,
        String authProvider) {
}
