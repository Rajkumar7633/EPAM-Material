package com.codeval.auth.service;

import com.codeval.auth.dto.AuthResponse;
import com.codeval.auth.dto.LoginRequest;
import com.codeval.auth.dto.RegisterUserRequest;
import com.codeval.auth.entity.AuthUserEntity;
import com.codeval.auth.repository.AuthUserRepository;
import com.codeval.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final JwtService jwtService;
  private final AuthUserRepository authUserRepository;
  private final PasswordEncoder passwordEncoder;

  public AuthService(JwtService jwtService, AuthUserRepository authUserRepository, PasswordEncoder passwordEncoder) {
    this.jwtService = jwtService;
    this.authUserRepository = authUserRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public AuthResponse login(LoginRequest request) {
    AuthUserEntity user = authUserRepository.findByEmail(request.email())
        .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
      throw new BadCredentialsException("Invalid credentials");
    }
    String accessToken = jwtService.generateAccessToken(request.email(), user.getRole());
    String refreshToken = jwtService.generateRefreshToken(request.email());
    return new AuthResponse(accessToken, refreshToken, "Bearer", 900, user.getRole());
  }

  public AuthResponse refresh(String refreshToken) {
    Claims claims = jwtService.parse(refreshToken);
    String subject = claims.getSubject();
    String role = authUserRepository.findByEmail(subject).map(AuthUserEntity::getRole).orElse("CANDIDATE");
    String newAccessToken = jwtService.generateAccessToken(subject, role);
    return new AuthResponse(newAccessToken, refreshToken, "Bearer", 900, role);
  }

  public void register(RegisterUserRequest request) {
    if (authUserRepository.findByEmail(request.email()).isPresent()) {
      throw new IllegalArgumentException("User already exists");
    }
    AuthUserEntity user = new AuthUserEntity();
    user.setEmail(request.email());
    user.setPassword(passwordEncoder.encode(request.password()));
    user.setRole(request.role());
    authUserRepository.save(user);
  }
}
