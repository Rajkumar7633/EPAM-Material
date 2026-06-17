package com.epam.edp.demo.dto.moderation;

public class ModerationRequest {
    private String content;

    public ModerationRequest(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
