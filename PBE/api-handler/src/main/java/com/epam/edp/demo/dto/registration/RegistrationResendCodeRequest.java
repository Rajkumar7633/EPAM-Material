package com.epam.edp.demo.dto.registration;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegistrationResendCodeRequest(
        @NotBlank @Email String email
) {}

