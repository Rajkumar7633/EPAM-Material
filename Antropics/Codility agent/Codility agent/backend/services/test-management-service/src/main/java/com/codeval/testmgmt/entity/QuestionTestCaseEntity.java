package com.codeval.testmgmt.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "question_test_cases")
public class QuestionTestCaseEntity {
  @Id
  private String id;

  @Indexed
  private String questionId;

  private String inputData;

  private String expectedOutput;

  private boolean hiddenCase;

  public String getId() {
    return id;
  }

  public String getQuestionId() {
    return questionId;
  }

  public void setQuestionId(String questionId) {
    this.questionId = questionId;
  }

  public String getInputData() {
    return inputData;
  }

  public void setInputData(String inputData) {
    this.inputData = inputData;
  }

  public String getExpectedOutput() {
    return expectedOutput;
  }

  public void setExpectedOutput(String expectedOutput) {
    this.expectedOutput = expectedOutput;
  }

  public boolean isHiddenCase() {
    return hiddenCase;
  }

  public void setHiddenCase(boolean hiddenCase) {
    this.hiddenCase = hiddenCase;
  }
}
