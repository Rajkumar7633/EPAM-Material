package com.codeval.testmgmt.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateQuestionRequest(
    @NotBlank String title,
    @NotBlank String statement,
    @NotEmpty List<String> languages,
    @Valid @NotEmpty List<TestCaseInput> testCases
) {
  public record TestCaseInput(
      @NotBlank String inputData,
      @NotBlank String expectedOutput,
      boolean hiddenCase
  ) {
  }
}
