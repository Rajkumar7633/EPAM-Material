package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.ForgotPasswordResponse;
import com.epam.edp.demo.dto.ResetPasswordResponse;

public interface PasswordRecoveryService {

    /**
     * Request password reset - generates token and sends email with reset link
     */
    ForgotPasswordResponse requestPasswordReset(String email);

    /**
     * Reset password using token
     */
    ResetPasswordResponse resetPassword(String token, String newPassword);
}

