package com.epam.edp.demo.dto;

public record SignInResponse(
        String idToken,
        String role,
        String userName,
        String email,
        String refreshToken,
        boolean mustChangePassword) {
}
