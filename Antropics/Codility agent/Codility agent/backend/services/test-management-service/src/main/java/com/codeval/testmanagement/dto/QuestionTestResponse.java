package com.codeval.testmanagement.dto;

import java.util.List;
import java.util.Map;

public class QuestionTestResponse {
    private Boolean success;
    private String message;
    private List<Map<String, Object>> results;

    public QuestionTestResponse() {}

    public QuestionTestResponse(Boolean success, String message, List<Map<String, Object>> results) {
        this.success = success;
        this.message = message;
        this.results = results;
    }

    public Boolean getSuccess() { return success; }
    public void setSuccess(Boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<Map<String, Object>> getResults() { return results; }
    public void setResults(List<Map<String, Object>> results) { this.results = results; }
}
