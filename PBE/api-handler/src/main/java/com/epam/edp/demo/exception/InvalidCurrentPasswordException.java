package com.epam.edp.demo.exception;

public class InvalidCurrentPasswordException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "Current password is incorrect";

    public InvalidCurrentPasswordException() {
        super(DEFAULT_MESSAGE);
    }
}
