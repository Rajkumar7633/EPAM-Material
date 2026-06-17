package com.epam.edp.demo.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.oauth2")
public class OAuth2Properties {

    /**
     * Frontend URI to redirect after successful OAuth2 login (with token params).
     */
    private String redirectUri = "http://localhost:5173/oauth2/callback";

    public String getRedirectUri() {
        return redirectUri;
    }

    public void setRedirectUri(String redirectUri) {
        this.redirectUri = redirectUri;
    }
}

