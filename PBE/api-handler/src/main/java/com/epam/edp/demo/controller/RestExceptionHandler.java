package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.MessageResponse;
import com.epam.edp.demo.exception.EmailAlreadyInUseException;
import com.epam.edp.demo.exception.EmailVerificationTokenNotFoundException;
import com.epam.edp.demo.exception.InvalidCurrentPasswordException;
import com.epam.edp.demo.exception.TooManyRequestsException;
import com.epam.edp.demo.service.UserAccountService;
import com.epam.edp.demo.service.impl.PasswordRecoveryServiceImpl;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
@Order(1)
public class RestExceptionHandler {

    private static final String EMAIL_ALREADY_EXISTS = "Email already exists";

    @ExceptionHandler(UserAccountService.EmailAlreadyRegisteredException.class)
    public ResponseEntity<MessageResponse> conflict(UserAccountService.EmailAlreadyRegisteredException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(EMAIL_ALREADY_EXISTS));
    }

    // Handles the race condition where two concurrent sign-ups bypass the existsByEmail check
    // and MongoDB's unique index rejects the second insert.
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<MessageResponse> duplicateKey(DuplicateKeyException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(EMAIL_ALREADY_EXISTS));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<MessageResponse> badCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse("Wrong password or email"));
    }

    @ExceptionHandler(InvalidCurrentPasswordException.class)
    public ResponseEntity<MessageResponse> invalidCurrentPassword(InvalidCurrentPasswordException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(EmailAlreadyInUseException.class)
    public ResponseEntity<MessageResponse> emailAlreadyInUse(EmailAlreadyInUseException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(EmailVerificationTokenNotFoundException.class)
    public ResponseEntity<MessageResponse> emailTokenNotFound(EmailVerificationTokenNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<MessageResponse> tooManyRequests(TooManyRequestsException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<MessageResponse> validation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(RestExceptionHandler::formatFieldError)
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(detail.isEmpty()
                ? "Invalid input provided"
                : detail));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<MessageResponse> illegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<MessageResponse> illegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(ex.getMessage()));
    }

    private static String formatFieldError(FieldError fe) {
        return fe.getField() + ": " + fe.getDefaultMessage();
    }

    @ExceptionHandler(PasswordRecoveryServiceImpl.InvalidResetTokenException.class)
    public ResponseEntity<MessageResponse> invalidResetToken(PasswordRecoveryServiceImpl.InvalidResetTokenException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(PasswordRecoveryServiceImpl.ExpiredResetTokenException.class)
    public ResponseEntity<MessageResponse> expiredResetToken(PasswordRecoveryServiceImpl.ExpiredResetTokenException ex) {
        return ResponseEntity.status(HttpStatus.GONE).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(com.epam.edp.demo.service.CaptchaService.CaptchaValidationException.class)
    public ResponseEntity<MessageResponse> captchaFailed(com.epam.edp.demo.service.CaptchaService.CaptchaValidationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(ex.getMessage()));
    }

    // ── Registration exceptions ───────────────────────────────────────────────

    @ExceptionHandler(com.epam.edp.demo.service.impl.RegistrationServiceImpl.EmailAlreadyRegisteredException.class)
    public ResponseEntity<MessageResponse> registrationEmailConflict(
            com.epam.edp.demo.service.impl.RegistrationServiceImpl.EmailAlreadyRegisteredException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(com.epam.edp.demo.service.impl.RegistrationServiceImpl.InvalidVerificationCodeException.class)
    public ResponseEntity<MessageResponse> invalidVerificationCode(
            com.epam.edp.demo.service.impl.RegistrationServiceImpl.InvalidVerificationCodeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(com.epam.edp.demo.service.impl.RegistrationServiceImpl.ExpiredVerificationCodeException.class)
    public ResponseEntity<MessageResponse> expiredVerificationCode(
            com.epam.edp.demo.service.impl.RegistrationServiceImpl.ExpiredVerificationCodeException ex) {
        return ResponseEntity.status(HttpStatus.GONE).body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(com.epam.edp.demo.service.impl.RegistrationServiceImpl.InvalidVerificationTokenException.class)
    public ResponseEntity<MessageResponse> invalidVerificationToken(
            com.epam.edp.demo.service.impl.RegistrationServiceImpl.InvalidVerificationTokenException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(ex.getMessage()));
    }
}
