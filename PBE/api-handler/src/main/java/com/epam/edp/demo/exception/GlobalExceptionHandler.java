package com.epam.edp.demo.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.util.Map;

@RestControllerAdvice
@Order(2)
public class GlobalExceptionHandler {

    private static final String MESSAGE_KEY = "message";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public void handleNotAcceptable(HttpMediaTypeNotAcceptableException ex,
                                    HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.NOT_ACCEPTABLE.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        MAPPER.writeValue(response.getOutputStream(),
                Map.of(MESSAGE_KEY, "Requested media type is not supported. Use application/json"));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(MESSAGE_KEY, ex.getMessage()));
    }

    @ExceptionHandler(TourFullyBookedException.class)
    public ResponseEntity<Map<String, String>> handleConflict(TourFullyBookedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(MESSAGE_KEY, ex.getMessage()));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, String>> handleUnauthorized(UnauthorizedException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(MESSAGE_KEY, ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(MESSAGE_KEY, ex.getMessage()));
    }

    /** Booking not in the right state for this operation (e.g. not BOOKED when uploading docs). */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(MESSAGE_KEY, ex.getMessage()));
    }

    /**
     * AWS S3 service-side errors (wrong bucket, access denied, region mismatch, etc.).
     * Returns 502 Bad Gateway so the frontend can show a meaningful message.
     */
    @ExceptionHandler(S3Exception.class)
    public ResponseEntity<Map<String, String>> handleS3Exception(S3Exception ex) {
        String msg = "S3 error (" + ex.statusCode() + "): " + ex.awsErrorDetails().errorMessage();
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(MESSAGE_KEY, msg));
    }

    /**
     * AWS SDK client-side errors (no credentials, network timeout, region not configured, etc.).
     * Returns 502 Bad Gateway.
     */
    @ExceptionHandler(SdkClientException.class)
    public ResponseEntity<Map<String, String>> handleSdkClientException(SdkClientException ex) {
        String msg = "AWS SDK error: " + ex.getMessage()
                + " — check AWS_ACCESS_KEY_ID / AWS_SECRET_ACCESS_KEY / AWS_REGION env vars.";
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(MESSAGE_KEY, msg));
    }

    /** Catch-all for RuntimeException wrapping IO errors from S3 upload. */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof S3Exception s3ex) {
            return handleS3Exception(s3ex);
        }
        if (cause instanceof SdkClientException sdkEx) {
            return handleSdkClientException(sdkEx);
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(MESSAGE_KEY, ex.getMessage() != null ? ex.getMessage() : "Unexpected server error"));
    }
}

