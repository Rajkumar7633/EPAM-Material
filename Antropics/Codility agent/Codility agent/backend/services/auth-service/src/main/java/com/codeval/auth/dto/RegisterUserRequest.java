package com.codeval.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterUserRequest(
    @Email @NotBlank String email,
    @NotBlank String password,
    @Pattern(regexp = "ADMIN|MANAGER|CANDIDATE") String role
) {
}
