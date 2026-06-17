package com.epam.edp.demo.dto.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AdminInviteRequestDTO(
        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        String email,

        @NotBlank(message = "type is required")
        @Pattern(regexp = "TRAVEL_AGENT|ADMIN", message = "type must be TRAVEL_AGENT or ADMIN")
        String type
) {
}

