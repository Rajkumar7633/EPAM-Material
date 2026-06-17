package com.epam.edp.demo.exception;

public class EmailVerificationTokenNotFoundException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "Email verification token not found or has expired";

    public EmailVerificationTokenNotFoundException() {
        super(DEFAULT_MESSAGE);
    }
}
