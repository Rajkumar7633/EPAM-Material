package com.officesupply.agents;

import com.officesupply.models.User;
import com.officesupply.repositories.UserRepository;
import com.officesupply.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserAgent {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditAgent auditAgent;

    public UserAgent(UserRepository userRepository, PasswordEncoder passwordEncoder,
                     JwtUtil jwtUtil, AuditAgent auditAgent) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.auditAgent = auditAgent;
    }

    public String authenticate(String email, String password) {
        User user = userRepository.findByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            auditAgent.logAction("LOGIN_FAILED", email, "Invalid credentials");
            throw new RuntimeException("Invalid credentials");
        }
        auditAgent.logAction("LOGIN_SUCCESS", email, "Role: " + user.getRole());
        return jwtUtil.generateToken(email, user.getRole());
    }

    public User signup(String email, String password, String role) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        User existing = userRepository.findByEmail(email);
        if (existing != null) {
            throw new RuntimeException("User already exists with email: " + email);
        }

        String assignedRole = (role != null && role.equalsIgnoreCase("ADMIN")) ? "ADMIN" : "EMPLOYEE";

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(assignedRole);
        User saved = userRepository.save(user);

        auditAgent.logAction("USER_REGISTERED", email, "Role: " + assignedRole);
        return saved;
    }

    public String getRole(String email) {
        User user = userRepository.findByEmail(email);
        return user != null ? user.getRole() : null;
    }

    public boolean isAdmin(String email) {
        String role = getRole(email);
        return "ADMIN".equalsIgnoreCase(role);
    }

    public boolean isEmployee(String email) {
        String role = getRole(email);
        return "EMPLOYEE".equalsIgnoreCase(role);
    }
}
