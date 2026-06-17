package com.codeval.auth.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class AuthExceptionHandler {

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException e) {
    String msg = e.getMessage() == null ? "Bad request" : e.getMessage();
    if (msg.contains("already exists")) {
      return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", msg));
    }
    return ResponseEntity.badRequest().body(Map.of("error", msg));
  }
}
