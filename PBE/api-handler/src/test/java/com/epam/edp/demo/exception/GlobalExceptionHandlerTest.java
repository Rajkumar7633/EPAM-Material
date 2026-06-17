package com.epam.edp.demo.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.HttpMediaTypeNotAcceptableException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleConflict_returns409() {
        TourFullyBookedException ex = new TourFullyBookedException("Tour is fully booked. No available capacity.");
        ResponseEntity<Map<String, String>> response = handler.handleConflict(ex);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertTrue(response.getBody().get("message").contains("fully booked"));
    }

    @Test
    void handleNotFound_returns404() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Tour not found");
        ResponseEntity<Map<String, String>> response = handler.handleNotFound(ex);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Tour not found", response.getBody().get("message"));
    }

    @Test
    void handleUnauthorized_returns401() {
        UnauthorizedException ex = new UnauthorizedException("Unauthorized");
        ResponseEntity<Map<String, String>> response = handler.handleUnauthorized(ex);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Unauthorized", response.getBody().get("message"));
    }

    @Test
    void handleBadRequest_returns400() {
        IllegalArgumentException ex = new IllegalArgumentException("Bad input");
        ResponseEntity<Map<String, String>> response = handler.handleBadRequest(ex);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Bad input", response.getBody().get("message"));
    }

    @Test
    void handleNotAcceptable_returns406() throws Exception {
        HttpMediaTypeNotAcceptableException ex = new HttpMediaTypeNotAcceptableException(List.of());
        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.handleNotAcceptable(ex, response);
        assertEquals(HttpStatus.NOT_ACCEPTABLE.value(), response.getStatus());
    }

    @Test
    void handleNotAcceptable_bodyContainsMessage() throws Exception {
        HttpMediaTypeNotAcceptableException ex = new HttpMediaTypeNotAcceptableException(List.of());
        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.handleNotAcceptable(ex, response);
        String body = response.getContentAsString();
        assertFalse(body.isEmpty(), "Response body should not be empty");
        assertTrue(body.contains("application/json"));
    }

    @Test
    void handleNotAcceptable_contentTypeIsJson() throws Exception {
        HttpMediaTypeNotAcceptableException ex = new HttpMediaTypeNotAcceptableException(List.of());
        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.handleNotAcceptable(ex, response);
        assertEquals("application/json", response.getContentType());
    }
}

