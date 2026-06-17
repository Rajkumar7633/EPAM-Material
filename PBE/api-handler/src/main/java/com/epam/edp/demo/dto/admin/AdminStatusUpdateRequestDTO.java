package com.epam.edp.demo.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AdminStatusUpdateRequestDTO(
        @NotBlank(message = "status is required")
        @Pattern(regexp = "ACTIVE|BLOCKED|ARCHIVED", message = "status must be ACTIVE, BLOCKED, or ARCHIVED")
        String status
) {
}

