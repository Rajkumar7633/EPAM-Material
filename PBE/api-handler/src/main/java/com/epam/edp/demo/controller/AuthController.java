package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.ForgotPasswordRequest;
import com.epam.edp.demo.dto.ForgotPasswordResponse;
import com.epam.edp.demo.dto.LogoutResponse;
import com.epam.edp.demo.dto.MeResponse;
import com.epam.edp.demo.dto.MessageResponse;
import com.epam.edp.demo.dto.RefreshRequest;
import com.epam.edp.demo.dto.RefreshResponse;
import com.epam.edp.demo.dto.ResetPasswordRequest;
import com.epam.edp.demo.dto.ResetPasswordResponse;
import com.epam.edp.demo.dto.SignInRequest;
import com.epam.edp.demo.dto.SignInResponse;
import com.epam.edp.demo.dto.SignUpRequest;
import com.epam.edp.demo.dto.SignUpResponse;
import com.epam.edp.demo.dto.registration.RegistrationCompleteRequest;
import com.epam.edp.demo.dto.registration.RegistrationInitiateRequest;
import com.epam.edp.demo.dto.registration.RegistrationInitiateResponse;
import com.epam.edp.demo.dto.registration.RegistrationResendCodeRequest;
import com.epam.edp.demo.dto.registration.RegistrationVerifyCodeRequest;
import com.epam.edp.demo.dto.registration.RegistrationVerifyCodeResponse;
import com.epam.edp.demo.service.AuthTicketService;
import com.epam.edp.demo.service.CurrentUserService;
import com.epam.edp.demo.service.LogoutService;
import com.epam.edp.demo.service.PasswordRecoveryService;
import com.epam.edp.demo.service.RegistrationService;
import com.epam.edp.demo.service.UserAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Authentication and session")
public class AuthController {

    private final UserAccountService userAccountService;
    private final AuthTicketService authTicketService;
    private final CurrentUserService currentUserService;
    private final LogoutService logoutService;
    private final PasswordRecoveryService passwordRecoveryService;
    private final com.epam.edp.demo.service.CaptchaService captchaService;
    private final RegistrationService registrationService;

    public AuthController(
            UserAccountService userAccountService,
            AuthTicketService authTicketService,
            CurrentUserService currentUserService,
            LogoutService logoutService,
            PasswordRecoveryService passwordRecoveryService,
            com.epam.edp.demo.service.CaptchaService captchaService,
            RegistrationService registrationService) {
        this.userAccountService = userAccountService;
        this.authTicketService = authTicketService;
        this.currentUserService = currentUserService;
        this.logoutService = logoutService;
        this.passwordRecoveryService = passwordRecoveryService;
        this.captchaService = captchaService;
        this.registrationService = registrationService;
    }

    @Operation(summary = "Register a new user; role assigned per US_3")
    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    public SignUpResponse signUp(@Valid @RequestBody SignUpRequest request) {
        captchaService.verify(request.captchaToken());
        userAccountService.register(request.firstName(), request.lastName(), request.email(), request.password());
        return new SignUpResponse("Account created successfully");
    }

    @Operation(summary = "Sign in; returns JWT with role claim")
    @PostMapping("/sign-in")
    public SignInResponse signIn(@Valid @RequestBody SignInRequest request) {
        return authTicketService.signIn(request);
    }

    @Operation(summary = "Refresh access token using a valid refresh token")
    @PostMapping("/refresh")
    public RefreshResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authTicketService.refresh(request);
    }

    @Operation(summary = "Current user profile (from JWT)")
    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public MeResponse me() {
        return currentUserService.currentProfile();
    }

    @Operation(summary = "Log out the current user")
    @PostMapping("/sign-out")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.OK)
    public LogoutResponse signOut() {
        logoutService.logout();
        return new LogoutResponse("Logged out successfully");
    }

    @Operation(summary = "Request password reset link via email")
    @PostMapping("/forgot-password")
    public ForgotPasswordResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return passwordRecoveryService.requestPasswordReset(request.email());
    }

    @Operation(summary = "Reset password using token from email link")
    @PostMapping("/reset-password")
    public ResetPasswordResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return passwordRecoveryService.resetPassword(request.token(), request.newPassword());
    }

    // ── Secure Registration (3-step) ──────────────────────────────────────────

    @Operation(summary = "Step 1 – Submit name + email; sends 6-digit verification code to email")
    @PostMapping("/register/initiate")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public RegistrationInitiateResponse registerInitiate(@Valid @RequestBody RegistrationInitiateRequest request) {
        captchaService.verify(request.captchaToken());
        return registrationService.initiateRegistration(request.firstName(), request.lastName(), request.email());
    }

    @Operation(summary = "Step 2 – Submit email + 6-digit code; returns a verificationToken")
    @PostMapping("/register/verify-code")
    public RegistrationVerifyCodeResponse registerVerifyCode(@Valid @RequestBody RegistrationVerifyCodeRequest request) {
        return registrationService.verifyCode(request.email(), request.code());
    }

    @Operation(summary = "Resend the 6-digit code to the given email")
    @PostMapping("/register/resend-code")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse registerResendCode(@Valid @RequestBody RegistrationResendCodeRequest request) {
        registrationService.resendCode(request.email());
        return new MessageResponse("If a pending registration exists for this email, a new code has been sent.");
    }

    @Operation(summary = "Step 3 – Submit verificationToken + password to create the account")
    @PostMapping("/register/complete")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse registerComplete(@Valid @RequestBody RegistrationCompleteRequest request) {
        registrationService.completeRegistration(request.verificationToken(), request.password());
        return new MessageResponse("Account created successfully. Please sign in.");
    }
}
