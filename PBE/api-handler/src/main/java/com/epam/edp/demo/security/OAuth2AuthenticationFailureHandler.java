package com.epam.edp.demo.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2AuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final OAuth2Properties oauth2Properties;

    public OAuth2AuthenticationFailureHandler(OAuth2Properties oauth2Properties) {
        this.oauth2Properties = oauth2Properties;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String errorMessage = exception.getLocalizedMessage() != null
                ? exception.getLocalizedMessage()
                : "Social login failed. Please try again.";

        String redirectUrl = UriComponentsBuilder.fromUriString(oauth2Properties.getRedirectUri())
                .queryParam("error", URLEncoder.encode(errorMessage, StandardCharsets.UTF_8))
                .build(true)
                .toUriString();

        response.sendRedirect(redirectUrl);
    }
}

