package com.codeval.testmanagement.dto;

public class QuestionFilter {
    private String difficulty;
    private String topic;
    private String subtopic;
    private String search;
    private Boolean published;

    public QuestionFilter() {}

    public QuestionFilter(String difficulty, String topic, String subtopic, String search, Boolean published) {
        this.difficulty = difficulty;
        this.topic = topic;
        this.subtopic = subtopic;
        this.search = search;
        this.published = published;
    }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getSubtopic() { return subtopic; }
    public void setSubtopic(String subtopic) { this.subtopic = subtopic; }

    public String getSearch() { return search; }
    public void setSearch(String search) { this.search = search; }

    public Boolean getPublished() { return published; }
    public void setPublished(Boolean published) { this.published = published; }
}
