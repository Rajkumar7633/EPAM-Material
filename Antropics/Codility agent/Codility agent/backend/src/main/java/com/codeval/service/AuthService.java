package com.codeval.service;

import com.codeval.dto.AuthRequest;
import com.codeval.dto.AuthResponse;
import com.codeval.entity.User;
import com.codeval.repository.UserRepository;
import com.codeval.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(AuthRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        User user = userOpt.get();
        
        if (!user.getIsActive()) {
            throw new RuntimeException("User account is inactive");
        }

        // For demo: validate password (normally use passwordEncoder.matches)
        if (request.getPassword() == null || !request.getPassword().equals("password")) {
            throw new RuntimeException("Invalid credentials");
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().toString());

        return AuthResponse.builder()
            .userId(user.getId())
            .email(user.getEmail())
            .name(user.getName())
            .role(user.getRole().toString())
            .token(token)
            .expiresIn(jwtUtil.getExpirationTime())
            .build();
    }

    public User registerUser(String email, String name, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
            .email(email)
            .name(name)
            .passwordHash(passwordEncoder.encode(password))
            .role(User.UserRole.USER)
            .isActive(true)
            .build();

        return userRepository.save(user);
    }

    public User getUserById(UUID userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
