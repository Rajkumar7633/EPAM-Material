package com.codeval.testmanagement.dto;

public class QuestionGenerationRequest {
    private String difficulty; // Easy, Medium, Hard
    private String topic;
    private String subtopic;
    private Integer numberOfQuestions;
    private Boolean includeTestCases;

    public QuestionGenerationRequest() {}

    public QuestionGenerationRequest(String difficulty, String topic, String subtopic, Integer numberOfQuestions, Boolean includeTestCases) {
        this.difficulty = difficulty;
        this.topic = topic;
        this.subtopic = subtopic;
        this.numberOfQuestions = numberOfQuestions;
        this.includeTestCases = includeTestCases;
    }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getSubtopic() { return subtopic; }
    public void setSubtopic(String subtopic) { this.subtopic = subtopic; }

    public Integer getNumberOfQuestions() { return numberOfQuestions; }
    public void setNumberOfQuestions(Integer numberOfQuestions) { this.numberOfQuestions = numberOfQuestions; }

    public Boolean getIncludeTestCases() { return includeTestCases; }
    public void setIncludeTestCases(Boolean includeTestCases) { this.includeTestCases = includeTestCases; }
}
