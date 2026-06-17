package com.banking.account.exception;
public class OverdraftLimitExceededException extends RuntimeException {
    public OverdraftLimitExceededException(String message) { super(message); }
}
