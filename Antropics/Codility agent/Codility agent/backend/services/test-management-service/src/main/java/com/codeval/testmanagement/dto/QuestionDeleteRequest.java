package com.codeval.testmanagement.dto;

import java.util.List;

public class QuestionDeleteRequest {
    private List<String> questionIds;

    public QuestionDeleteRequest() {}

    public QuestionDeleteRequest(List<String> questionIds) {
        this.questionIds = questionIds;
    }

    public List<String> getQuestionIds() { return questionIds; }
    public void setQuestionIds(List<String> questionIds) { this.questionIds = questionIds; }
}
