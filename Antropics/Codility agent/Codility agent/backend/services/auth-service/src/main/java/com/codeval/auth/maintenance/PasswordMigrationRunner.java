package com.codeval.auth.maintenance;

import com.codeval.auth.entity.AuthUserEntity;
import com.codeval.auth.repository.AuthUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordMigrationRunner implements ApplicationRunner {
  private final boolean enabled;
  private final AuthUserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public PasswordMigrationRunner(
      @Value("${auth.migrate-plaintext-passwords:false}") boolean enabled,
      AuthUserRepository userRepository,
      PasswordEncoder passwordEncoder) {
    this.enabled = enabled;
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (!enabled) {
      return;
    }
    for (AuthUserEntity user : userRepository.findAll()) {
      String pwd = user.getPassword();
      if (pwd != null && !pwd.startsWith("$2a$") && !pwd.startsWith("$2b$") && !pwd.startsWith("$2y$")) {
        user.setPassword(passwordEncoder.encode(pwd));
        userRepository.save(user);
      }
    }
  }
}
