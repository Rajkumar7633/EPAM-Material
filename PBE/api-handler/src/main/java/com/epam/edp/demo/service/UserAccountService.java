package com.epam.edp.demo.service;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.role.RoleAssignmentPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserAccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleAssignmentPolicy roleAssignmentPolicy;

    public UserAccountService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            RoleAssignmentPolicy roleAssignmentPolicy) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleAssignmentPolicy = roleAssignmentPolicy;
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    public User register(String firstName, String lastName, String rawEmail, String rawPassword) {
        String email = normalizeEmail(rawEmail);
        var existing = userRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent()) {
            if (existing.get().isMustChangePassword()) {
                throw new IllegalStateException(
                        "An invitation is pending for this email. Sign in with your temporary password from email.");
            }
            throw new EmailAlreadyRegisteredException(email);
        }
        Role role = roleAssignmentPolicy.resolveRoleForNewUser(email);
        String hash = passwordEncoder.encode(rawPassword);
        User user = new User(email, hash, firstName.trim(), lastName.trim(), role);
        return userRepository.save(user);
    }

    public static final class EmailAlreadyRegisteredException extends RuntimeException {
        public EmailAlreadyRegisteredException(String email) {
            super("Email already exists: " + email);
        }
    }
}
