package com.codeval.candidate.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record InviteRequest(
    @Email @NotBlank String email,
    String questionId,
    @Min(300) Integer durationSeconds
) {
}
