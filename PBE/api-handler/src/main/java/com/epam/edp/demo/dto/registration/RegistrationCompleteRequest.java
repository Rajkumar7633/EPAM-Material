package com.epam.edp.demo.dto.registration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationCompleteRequest(
        @NotBlank String verificationToken,
        @NotBlank @Size(min = 8, max = 128) String password
) {}

