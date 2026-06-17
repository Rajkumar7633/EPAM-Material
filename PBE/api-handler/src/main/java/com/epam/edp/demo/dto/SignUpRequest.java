package com.epam.edp.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignUpRequest(
        @NotBlank @Size(max = 120)
        @Pattern(regexp = "^[\\p{L} .'-]+$", message = "must contain only letters, spaces, hyphens, apostrophes, or dots")
        String firstName,
        @NotBlank @Size(max = 120)
        @Pattern(regexp = "^[\\p{L} .'-]+$", message = "must contain only letters, spaces, hyphens, apostrophes, or dots")
        String lastName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 128) String password,
        @NotBlank String captchaToken) {
}
