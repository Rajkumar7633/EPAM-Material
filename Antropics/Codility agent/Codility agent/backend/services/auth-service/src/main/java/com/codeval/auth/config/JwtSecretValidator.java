package com.codeval.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class JwtSecretValidator implements ApplicationRunner {
  private final String jwtSecret;

  public JwtSecretValidator(@Value("${security.jwt.secret}") String jwtSecret) {
    this.jwtSecret = jwtSecret;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (jwtSecret == null || jwtSecret.length() < 32 || jwtSecret.contains("change-me")) {
      throw new IllegalStateException("JWT secret is missing/weak. Set strong JWT_SECRET env value.");
    }
  }
}
