package com.epam.edp.demo.exception;

public class EmailAlreadyInUseException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "Email address is already in use";

    public EmailAlreadyInUseException() {
        super(DEFAULT_MESSAGE);
    }
}
