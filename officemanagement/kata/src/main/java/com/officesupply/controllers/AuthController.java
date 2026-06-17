package com.officesupply.controllers;

import com.officesupply.agents.UserAgent;
import com.officesupply.dto.LoginRequest;
import com.officesupply.dto.LoginResponse;
import com.officesupply.dto.SignupRequest;
import com.officesupply.dto.SignupResponse;
import com.officesupply.models.User;
import com.officesupply.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserAgent userAgent;
    private final JwtUtil jwtUtil;

    public AuthController(UserAgent userAgent, JwtUtil jwtUtil) {
        this.userAgent = userAgent;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            String token = userAgent.authenticate(request.getEmail(), request.getPassword());
            String role = jwtUtil.extractRole(token);
            return ResponseEntity.ok(new LoginResponse(token, role, request.getEmail()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        try {
            User user = userAgent.signup(request.getEmail(), request.getPassword(), request.getRole());
            return ResponseEntity.ok(new SignupResponse(
                    "User registered successfully", user.getEmail(), user.getRole()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }

    @GetMapping("/role/{email}")
    public ResponseEntity<?> getRole(@PathVariable String email) {
        String role = userAgent.getRole(email);
        if (role == null) {
            return ResponseEntity.status(404).body("User not found");
        }
        return ResponseEntity.ok(java.util.Map.of("email", email, "role", role));
    }
}
