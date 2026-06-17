package com.epam.edp.demo.dto.registration;

/**
 * devCode is only populated in local-dev when email sending fails,
 * so developers can still test the verification flow without real email.
 */
public record RegistrationInitiateResponse(String message, String maskedEmail, String devCode) {
    public RegistrationInitiateResponse(String message, String maskedEmail) {
        this(message, maskedEmail, null);
    }
}


