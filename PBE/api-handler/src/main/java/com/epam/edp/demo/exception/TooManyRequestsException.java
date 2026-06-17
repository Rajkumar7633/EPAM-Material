package com.epam.edp.demo.exception;

public class TooManyRequestsException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "Too many requests. Please try again later.";

    public TooManyRequestsException() {
        super(DEFAULT_MESSAGE);
    }
}
