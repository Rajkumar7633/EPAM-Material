package com.codeval.testmgmt.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTestRequest(@NotBlank String title) {
}
