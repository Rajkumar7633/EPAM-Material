package com.codeval.testmanagement.dto;

import java.util.List;
import java.util.Map;

public class QuestionGenerationResponse {
    private Boolean success;
    private String message;
    private List<Map<String, Object>> questions;

    public QuestionGenerationResponse() {}

    public QuestionGenerationResponse(Boolean success, String message, List<Map<String, Object>> questions) {
        this.success = success;
        this.message = message;
        this.questions = questions;
    }

    public Boolean getSuccess() { return success; }
    public void setSuccess(Boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<Map<String, Object>> getQuestions() { return questions; }
    public void setQuestions(List<Map<String, Object>> questions) { this.questions = questions; }
}
