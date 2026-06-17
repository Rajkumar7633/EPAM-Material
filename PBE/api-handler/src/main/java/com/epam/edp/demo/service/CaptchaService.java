package com.epam.edp.demo.service;

public interface CaptchaService {
    /**
     * Verifies a reCAPTCHA token with Google's siteverify API.
     * Throws CaptchaValidationException if the token is null, blank, or fails server-side verification.
     */
    void verify(String captchaToken);

    class CaptchaValidationException extends RuntimeException {
        public CaptchaValidationException(String message) {
            super(message);
        }
    }
}
