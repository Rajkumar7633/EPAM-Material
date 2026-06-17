package com.epam.edp.demo.dto;

public record ForgotPasswordResponse(
        String message,
        String maskedEmail  // e.g., "j***@example.com" for privacy
) {
}

