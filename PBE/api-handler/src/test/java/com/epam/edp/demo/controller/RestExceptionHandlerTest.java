package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.MessageResponse;
import com.epam.edp.demo.service.UserAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.*;

class RestExceptionHandlerTest {

    private final RestExceptionHandler handler = new RestExceptionHandler();

    @Test
    void conflict_emailAlreadyRegistered_returns409() {
        UserAccountService.EmailAlreadyRegisteredException ex =
                new UserAccountService.EmailAlreadyRegisteredException("test@example.com");

        ResponseEntity<MessageResponse> response = handler.conflict(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Email already exists", response.getBody().message());
    }

    @Test
    void duplicateKey_returns409() {
        DuplicateKeyException ex = new DuplicateKeyException("Duplicate key");

        ResponseEntity<MessageResponse> response = handler.duplicateKey(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Email already exists", response.getBody().message());
    }

    @Test
    void badCredentials_returns400() {
        BadCredentialsException ex = new BadCredentialsException("Bad credentials");

        ResponseEntity<MessageResponse> response = handler.badCredentials(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Wrong password or email", response.getBody().message());
    }

    private static MethodArgumentNotValidException buildValidationEx(BeanPropertyBindingResult bindingResult) {
        try {
            return new MethodArgumentNotValidException((MethodParameter) null, bindingResult);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void validation_withFieldErrors_returns400WithDetails() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new FieldError("target", "email", "must not be blank"));

        ResponseEntity<MessageResponse> response = handler.validation(buildValidationEx(bindingResult));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().message().contains("email"));
        assertTrue(response.getBody().message().contains("must not be blank"));
    }

    @Test
    void validation_noFieldErrors_returnsDefaultMessage() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");

        ResponseEntity<MessageResponse> response = handler.validation(buildValidationEx(bindingResult));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid input provided", response.getBody().message());
    }

    @Test
    void validation_multipleFieldErrors_joinsWithSemicolon() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new FieldError("target", "email", "invalid email"));
        bindingResult.addError(new FieldError("target", "password", "too short"));

        ResponseEntity<MessageResponse> response = handler.validation(buildValidationEx(bindingResult));

        String message = response.getBody().message();
        assertTrue(message.contains(";"));
        assertTrue(message.contains("email"));
        assertTrue(message.contains("password"));
    }
}
