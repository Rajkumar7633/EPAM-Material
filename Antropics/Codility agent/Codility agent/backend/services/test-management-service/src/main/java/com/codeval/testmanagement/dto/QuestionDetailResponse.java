package com.codeval.testmanagement.dto;

import java.util.List;
import java.util.Map;

public class QuestionDetailResponse {
    private String id;
    private String title;
    private String problemStatement;
    private String difficulty;
    private String topic;
    private String subtopic;
    private String sampleSolution;
    private List<Map<String, Object>> testCases;
    private List<Map<String, Object>> drafts;

    public QuestionDetailResponse() {}

    public QuestionDetailResponse(String id, String title, String problemStatement, String difficulty, String topic, String subtopic, String sampleSolution, List<Map<String, Object>> testCases, List<Map<String, Object>> drafts) {
        this.id = id;
        this.title = title;
        this.problemStatement = problemStatement;
        this.difficulty = difficulty;
        this.topic = topic;
        this.subtopic = subtopic;
        this.sampleSolution = sampleSolution;
        this.testCases = testCases;
        this.drafts = drafts;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getProblemStatement() { return problemStatement; }
    public void setProblemStatement(String problemStatement) { this.problemStatement = problemStatement; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getSubtopic() { return subtopic; }
    public void setSubtopic(String subtopic) { this.subtopic = subtopic; }

    public String getSampleSolution() { return sampleSolution; }
    public void setSampleSolution(String sampleSolution) { this.sampleSolution = sampleSolution; }

    public List<Map<String, Object>> getTestCases() { return testCases; }
    public void setTestCases(List<Map<String, Object>> testCases) { this.testCases = testCases; }

    public List<Map<String, Object>> getDrafts() { return drafts; }
    public void setDrafts(List<Map<String, Object>> drafts) { this.drafts = drafts; }
}
