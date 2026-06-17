package com.codeval.candidate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ProctoringEventRequest(
    @NotBlank String eventType,
    @Min(0) @Max(100) int riskScore,
    @NotBlank String details
) {
}
