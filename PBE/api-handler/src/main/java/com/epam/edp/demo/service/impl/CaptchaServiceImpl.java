package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.service.CaptchaService;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
public class CaptchaServiceImpl implements CaptchaService {

    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    private final String secretKey;
    private final RestTemplate restTemplate;

    public CaptchaServiceImpl(
            @Value("${recaptcha.secret-key}") String secretKey,
            RestTemplateBuilder restTemplateBuilder) {
        this.secretKey = secretKey;
        this.restTemplate = restTemplateBuilder.build();
    }

    @Override
    public void verify(String captchaToken) {
        if (captchaToken == null || captchaToken.isBlank()) {
            throw new CaptchaValidationException("CAPTCHA token is missing. Please complete the CAPTCHA and try again.");
        }

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("secret", secretKey);
        params.add("response", captchaToken);

        GoogleRecaptchaResponse response = restTemplate.postForObject(
                VERIFY_URL, params, GoogleRecaptchaResponse.class);

        if (response == null || !response.success()) {
            throw new CaptchaValidationException("CAPTCHA validation failed. Please try again.");
        }
    }

    record GoogleRecaptchaResponse(
            boolean success,
            @JsonProperty("error-codes") java.util.List<String> errorCodes) {
    }
}
