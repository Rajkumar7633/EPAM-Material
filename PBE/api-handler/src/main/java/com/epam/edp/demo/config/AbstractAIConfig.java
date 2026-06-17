package com.epam.edp.demo.config;

public abstract class AbstractAIConfig {

    private boolean enabled = true;
    private String endpoint = "https://ai-proxy.lab.epam.com/";
    private String apiKey;
    private String model = "gpt-4.1-mini-2025-04-14";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}
