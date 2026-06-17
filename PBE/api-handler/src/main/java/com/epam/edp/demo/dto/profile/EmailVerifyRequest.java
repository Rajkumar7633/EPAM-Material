package com.epam.edp.demo.dto.profile;

import jakarta.validation.constraints.NotBlank;

public record EmailVerifyRequest(
        @NotBlank String token) {
}
