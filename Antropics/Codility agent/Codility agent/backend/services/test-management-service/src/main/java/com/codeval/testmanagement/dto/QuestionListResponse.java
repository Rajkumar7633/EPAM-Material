package com.codeval.testmanagement.dto;

import java.util.List;
import java.util.Map;

public class QuestionListResponse {
    private List<Map<String, Object>> questions;
    private Integer total;
    private Integer page;
    private Integer size;

    public QuestionListResponse() {}

    public QuestionListResponse(List<Map<String, Object>> questions, Integer total, Integer page, Integer size) {
        this.questions = questions;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public List<Map<String, Object>> getQuestions() { return questions; }
    public void setQuestions(List<Map<String, Object>> questions) { this.questions = questions; }

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }
}
