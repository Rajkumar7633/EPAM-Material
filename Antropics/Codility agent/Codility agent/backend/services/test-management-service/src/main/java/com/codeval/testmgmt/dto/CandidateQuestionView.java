package com.codeval.testmgmt.dto;

import java.util.List;

public record CandidateQuestionView(
    String questionId,
    String title,
    String statement,
    List<String> languages,
    List<VisibleTestCase> sampleTestCases,
    int hiddenTestCaseCount
) {
  public record VisibleTestCase(String inputData, String expectedOutput) {
  }
}
