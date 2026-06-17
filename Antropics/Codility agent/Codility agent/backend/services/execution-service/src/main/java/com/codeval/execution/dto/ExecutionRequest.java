package com.codeval.execution.dto;

import jakarta.validation.constraints.NotBlank;

public record ExecutionRequest(
    @NotBlank String sessionId,
    @NotBlank String questionId,
    @NotBlank String language,
    @NotBlank String sourceCode
) {
}
