package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.domain.PendingRegistration;
import com.epam.edp.demo.dto.registration.RegistrationInitiateResponse;
import com.epam.edp.demo.dto.registration.RegistrationVerifyCodeResponse;
import com.epam.edp.demo.repository.PendingRegistrationRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.EmailService;
import com.epam.edp.demo.service.RegistrationService;
import com.epam.edp.demo.service.UserAccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationServiceImpl.class);

    private final PendingRegistrationRepository pendingRepo;
    private final UserRepository userRepository;
    private final UserAccountService userAccountService;
    private final EmailService emailService;
    private final Environment environment;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.registration.code-expiration-minutes:30}")
    private int codeExpirationMinutes;

    public RegistrationServiceImpl(
            PendingRegistrationRepository pendingRepo,
            UserRepository userRepository,
            UserAccountService userAccountService,
            EmailService emailService,
            Environment environment) {
        this.pendingRepo = pendingRepo;
        this.userRepository = userRepository;
        this.userAccountService = userAccountService;
        this.emailService = emailService;
        this.environment = environment;
    }

    // ── Step 1: Initiate ──────────────────────────────────────────────────────

    @Override
    @Transactional
    public RegistrationInitiateResponse initiateRegistration(String firstName, String lastName, String rawEmail) {
        String email = rawEmail.trim().toLowerCase();

        // Check if already fully registered
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new EmailAlreadyRegisteredException(email);
        }

        // Delete any old pending record for this email (resend scenario)
        pendingRepo.deleteByEmail(email);

        String code = generateCode();
        long validitySeconds = (long) codeExpirationMinutes * 60;
        PendingRegistration pending = new PendingRegistration(
                email, firstName.trim(), lastName.trim(), code, validitySeconds);
        pendingRepo.save(pending);

        try {
            emailService.sendRegistrationVerificationCode(email, firstName.trim(), code, codeExpirationMinutes);
            log.info("Registration verification code sent to {}", maskEmail(email));
        } catch (Exception e) {
            log.error("Failed to send registration code to {}: {}", maskEmail(email), e.getMessage());
            log.warn("=== LOCAL DEV: Registration verification code for {} ===", maskEmail(email));
            log.warn("Code: {}", code);
            log.warn("======================================================");
            // In local dev, return the code in the response so devs can test without real email
            boolean isLocalDev = Arrays.asList(environment.getActiveProfiles()).contains("local");
            if (isLocalDev) {
                return new RegistrationInitiateResponse(
                        "⚠ Email sending failed (check app-local.log). DEV code below.",
                        maskEmail(email),
                        code
                );
            }
        }

        return new RegistrationInitiateResponse(
                "A verification code has been sent to your email address.",
                maskEmail(email)
        );
    }

    // ── Step 2: Verify Code ───────────────────────────────────────────────────

    @Override
    @Transactional
    public RegistrationVerifyCodeResponse verifyCode(String rawEmail, String code) {
        String email = rawEmail.trim().toLowerCase();

        PendingRegistration pending = pendingRepo.findByEmail(email)
                .orElseThrow(() -> new InvalidVerificationCodeException("Invalid or expired verification code."));

        if (pending.isExpired()) {
            pendingRepo.delete(pending);
            throw new ExpiredVerificationCodeException("Verification code has expired. Please start registration again.");
        }

        if (!pending.getCode().equals(code.trim())) {
            throw new InvalidVerificationCodeException("The verification code is incorrect.");
        }

        // Mark verified and issue a one-time token for the "set password" step
        String verificationToken = UUID.randomUUID().toString();
        pending.setCodeVerified(true);
        pending.setVerificationToken(verificationToken);
        // Extend expiry by 30 min so user has time to set password
        pending.setExpiresAt(Instant.now().plusSeconds(30 * 60L));
        pendingRepo.save(pending);

        log.info("Email verified for pending registration: {}", maskEmail(email));

        return new RegistrationVerifyCodeResponse(
                verificationToken,
                "Email verified successfully. Please set your password."
        );
    }

    // ── Resend Code ───────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void resendCode(String rawEmail) {
        String email = rawEmail.trim().toLowerCase();

        // Security: always return success to prevent enumeration
        pendingRepo.findByEmail(email).ifPresent(pending -> {
            String code = generateCode();
            long validitySeconds = (long) codeExpirationMinutes * 60;
            pending.setCode(code);
            pending.setExpiresAt(Instant.now().plusSeconds(validitySeconds));
            pending.setCodeVerified(false);
            pending.setVerificationToken(null);
            pendingRepo.save(pending);

            try {
                emailService.sendRegistrationVerificationCode(
                        email, pending.getFirstName(), code, codeExpirationMinutes);
                log.info("Resent registration code to {}", maskEmail(email));
            } catch (Exception e) {
                log.error("Failed to resend code to {}: {}", maskEmail(email), e.getMessage());
                log.warn("=== LOCAL DEV: Resent code for {} ===", maskEmail(email));
                log.warn("Code: {}", code);
            }
        });
    }

    // ── Step 3: Complete (set password) ──────────────────────────────────────

    @Override
    @Transactional
    public void completeRegistration(String verificationToken, String password) {
        PendingRegistration pending = pendingRepo.findByVerificationToken(verificationToken)
                .orElseThrow(() -> new InvalidVerificationTokenException("Invalid or expired registration session."));

        if (!pending.isCodeVerified()) {
            throw new InvalidVerificationTokenException("Email has not been verified yet.");
        }

        if (pending.isExpired()) {
            pendingRepo.delete(pending);
            throw new InvalidVerificationTokenException("Registration session has expired. Please start again.");
        }

        // Create the user account
        userAccountService.register(
                pending.getFirstName(),
                pending.getLastName(),
                pending.getEmail(),
                password
        );

        // Clean up pending record
        pendingRepo.delete(pending);

        log.info("Registration completed for: {}", maskEmail(pending.getEmail()));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String generateCode() {
        int code = secureRandom.nextInt(900000) + 100000; // 100000–999999
        return String.valueOf(code);
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        String[] parts = email.split("@");
        String local = parts[0];
        String domain = parts[1];
        if (local.length() <= 2) return local.charAt(0) + "***@" + domain;
        return local.charAt(0) + "***" + local.charAt(local.length() - 1) + "@" + domain;
    }

    // ── Exception types ───────────────────────────────────────────────────────

    public static class EmailAlreadyRegisteredException extends RuntimeException {
        public EmailAlreadyRegisteredException(String email) {
            super("An account with this email address already exists.");
        }
    }

    public static class InvalidVerificationCodeException extends RuntimeException {
        public InvalidVerificationCodeException(String message) { super(message); }
    }

    public static class ExpiredVerificationCodeException extends RuntimeException {
        public ExpiredVerificationCodeException(String message) { super(message); }
    }

    public static class InvalidVerificationTokenException extends RuntimeException {
        public InvalidVerificationTokenException(String message) { super(message); }
    }
}

