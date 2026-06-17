package com.codeval.testmanagement.dto;

public class QuestionTestRequest {
    private String code;
    private Object testCases;

    public QuestionTestRequest() {}

    public QuestionTestRequest(String code, Object testCases) {
        this.code = code;
        this.testCases = testCases;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Object getTestCases() { return testCases; }
    public void setTestCases(Object testCases) { this.testCases = testCases; }
}
