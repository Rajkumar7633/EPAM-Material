package com.epam.edp.demo.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.util.TemporaryPasswordGenerator;

@Service
public class StaffInvitationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.staff-invitation.expiration-hours:24}")
    private int expirationHours;

    @Value("${app.staff-invitation.login-url:http://localhost:5173/login}")
    private String loginUrl;

    public StaffInvitationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public String provisionAndSendInvitation(String normalizedEmail, Role role, String roleLabel) {
        var existingOpt = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (existingOpt.isPresent()) {
            User existing = existingOpt.get();
            if (!existing.isMustChangePassword()) {
                throw new IllegalArgumentException("Email is already registered");
            }
            if (existing.isInvitationExpired()) {
                userRepository.delete(existing);
            } else {
                throw new IllegalArgumentException("Invitation is already pending for this email");
            }
        }

        String temporaryPassword = TemporaryPasswordGenerator.generate();
        Instant expiresAt = Instant.now().plus(expirationHours, ChronoUnit.HOURS);

        User user = new User(
                normalizedEmail,
                passwordEncoder.encode(temporaryPassword),
                "Invited",
                "User",
                role);
        user.setMustChangePassword(true);
        user.setCredentialExpiresAt(expiresAt);
        userRepository.save(user);

        emailService.sendStaffInvitationEmail(
                normalizedEmail,
                roleLabel,
                temporaryPassword,
                expirationHours,
                loginUrl);

        return roleLabel + " invited successfully. Login credentials were sent by email.";
    }

    public String resendInvitation(User user, String roleLabel) {
        if (!user.isMustChangePassword()) {
            throw new IllegalStateException("Only invited staff accounts can have invitations resent");
        }
        if (!user.isInvitationExpired()) {
            throw new IllegalStateException("Invitation has not expired yet");
        }

        String temporaryPassword = TemporaryPasswordGenerator.generate();
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setCredentialExpiresAt(Instant.now().plus(expirationHours, ChronoUnit.HOURS));
        userRepository.save(user);

        emailService.sendStaffInvitationEmail(
                user.getEmail(),
                roleLabel,
                temporaryPassword,
                expirationHours,
                loginUrl);

        return "Invitation resent successfully. New login credentials were sent by email.";
    }
}
