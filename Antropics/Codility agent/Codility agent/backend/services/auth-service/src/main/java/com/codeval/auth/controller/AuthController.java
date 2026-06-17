package com.codeval.auth.controller;

import com.codeval.auth.dto.AuthResponse;
import com.codeval.auth.dto.LoginRequest;
import com.codeval.auth.dto.RegisterUserRequest;
import com.codeval.auth.dto.RefreshRequest;
import com.codeval.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest payload) {
    return ResponseEntity.ok(authService.login(payload));
  }

  @PostMapping("/refresh")
  public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest payload) {
    return ResponseEntity.ok(authService.refresh(payload.refreshToken()));
  }

  @PostMapping("/users")
  public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterUserRequest payload) {
    authService.register(payload);
    return ResponseEntity.ok(Map.of("message", "User registered"));
  }

  @GetMapping("/me")
  public ResponseEntity<Map<String, String>> me(Authentication authentication) {
    return ResponseEntity.ok(Map.of("email", String.valueOf(authentication.getPrincipal())));
  }

  @PostMapping("/verify")
  public ResponseEntity<Map<String, Object>> verifyToken(@RequestBody Map<String, String> request) {
    try {
      String token = request.get("token");
      // TODO: Implement actual token verification
      // For now, return a mock response
      return ResponseEntity.ok(Map.of(
        "valid", true,
        "role", "admin", // This should be extracted from token
        "email", "admin@codeval.com"
      ));
    } catch (Exception e) {
      return ResponseEntity.badRequest().body(Map.of(
        "valid", false,
        "message", e.getMessage()
      ));
    }
  }

  @GetMapping("/health")
  public ResponseEntity<Map<String, String>> health() {
    return ResponseEntity.ok(Map.of("service", "auth-service", "status", "UP"));
  }
}
