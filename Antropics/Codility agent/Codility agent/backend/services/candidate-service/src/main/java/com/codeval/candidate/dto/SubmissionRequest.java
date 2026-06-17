package com.codeval.candidate.dto;

import jakarta.validation.constraints.NotBlank;

public record SubmissionRequest(
    @NotBlank String questionId,
    @NotBlank String language,
    @NotBlank String sourceCode
) {
}
