package com.epam.edp.demo.dto;

import java.util.UUID;

public record MeResponse(
        UUID userId,
        String email,
        String userName,
        String role,
        boolean mustChangePassword) {
}
