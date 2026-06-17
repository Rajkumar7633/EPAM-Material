package com.codeval.candidate.dto;

import jakarta.validation.constraints.NotBlank;

public record CodeAutosaveRequest(
    @NotBlank String questionId,
    @NotBlank String language,
    @NotBlank String sourceCode
) {
}
