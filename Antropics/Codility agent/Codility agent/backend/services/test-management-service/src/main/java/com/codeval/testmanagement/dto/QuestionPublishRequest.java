package com.codeval.testmanagement.dto;

import java.util.List;
import java.util.Map;

public class QuestionPublishRequest {
    private String problemStatement;
    private String sampleSolution;
    private List<Map<String, Object>> testCases;

    public QuestionPublishRequest() {}

    public QuestionPublishRequest(String problemStatement, String sampleSolution, List<Map<String, Object>> testCases) {
        this.problemStatement = problemStatement;
        this.sampleSolution = sampleSolution;
        this.testCases = testCases;
    }

    public String getProblemStatement() { return problemStatement; }
    public void setProblemStatement(String problemStatement) { this.problemStatement = problemStatement; }

    public String getSampleSolution() { return sampleSolution; }
    public void setSampleSolution(String sampleSolution) { this.sampleSolution = sampleSolution; }

    public List<Map<String, Object>> getTestCases() { return testCases; }
    public void setTestCases(List<Map<String, Object>> testCases) { this.testCases = testCases; }
}
