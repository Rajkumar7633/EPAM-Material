package com.epam.inventory.exception;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for the InventoryService microservice.
 * Converts validation errors, Feign communication failures, and malformed
 * requests into structured error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles Bean Validation failures triggered by {@code @Valid}.
     *
     * @return 400 Bad Request with a list of field-level constraint violations
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.toList());

        logger.warn("Validation failed: {}", errors);

        return ResponseEntity.badRequest().body(Map.of(
                "status", HttpStatus.BAD_REQUEST.value(),
                "message", "Validation failed",
                "timestamp", LocalDateTime.now().toString(),
                "errors", errors
        ));
    }

    /**
     * Handles malformed JSON in the request body.
     *
     * @return 400 Bad Request with a descriptive message
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleMalformedJson(HttpMessageNotReadableException ex) {
        logger.warn("Malformed JSON request: {}", ex.getMessage());

        return ResponseEntity.badRequest().body(Map.of(
                "status", HttpStatus.BAD_REQUEST.value(),
                "message", "Malformed JSON request body",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Handles cases where a referenced product does not exist in ProductService.
     * Thrown by the Feign fallback factory when ProductService returns 404.
     *
     * @return 404 Not Found
     */
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductNotFound(ProductNotFoundException ex) {
        logger.warn("Product not found: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "status", HttpStatus.NOT_FOUND.value(),
                "message", ex.getMessage(),
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Handles cases where ProductService is unreachable or the circuit breaker is open.
     * Thrown by the Feign fallback factory when connection/network failures occur.
     *
     * @return 503 Service Unavailable
     */
    @ExceptionHandler(ProductServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleServiceUnavailable(ProductServiceUnavailableException ex) {
        logger.error("ProductService unavailable: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", HttpStatus.SERVICE_UNAVAILABLE.value(),
                "message", ex.getMessage(),
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Catch-all for raw {@link FeignException}s that bypass the fallback factory
     * (e.g. when the circuit breaker is disabled). Maps 404 to 404, everything
     * else to 503.
     *
     * @return 404 or 503 depending on the underlying HTTP status
     */
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handleFeignException(FeignException ex) {
        logger.error("Unhandled FeignException — status={}, message={}", ex.status(), ex.getMessage());

        if (ex.status() == 404) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", HttpStatus.NOT_FOUND.value(),
                    "message", "Requested resource not found in ProductService",
                    "timestamp", LocalDateTime.now().toString()
            ));
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", HttpStatus.SERVICE_UNAVAILABLE.value(),
                "message", "ProductService is currently unavailable. Please try again later.",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
