package com.epam.edp.demo.dto.profile;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

        @Size(max = 120, message = "First name must not exceed 120 characters")
        @Pattern(
                regexp = "^[\\p{L} .'-]+$",
                message = "First name must contain only letters, spaces, hyphens, apostrophes, or dots"
        )
        String firstName,

        @Size(max = 120, message = "Last name must not exceed 120 characters")
        @Pattern(
                regexp = "^[\\p{L} .'-]+$",
                message = "Last name must contain only letters, spaces, hyphens, apostrophes, or dots"
        )
        String lastName,

        @Pattern(
                regexp = "^(https?://.*)?$",
                message = "Photo URL must be a valid HTTP or HTTPS URL"
        )
        String photoUrl) {
}
