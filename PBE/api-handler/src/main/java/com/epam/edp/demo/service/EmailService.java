package com.epam.edp.demo.service;

public interface EmailService {

    void sendReportEmail(String toAddress, String subject, String body, byte[] attachmentBytes, String attachmentName);

    void sendEmailVerificationEmail(String toAddress, String token);

    void sendPasswordResetEmail(String toAddress, String resetLink, int expirationMinutes);

    void sendStaffInvitationEmail(
            String toAddress,
            String roleLabel,
            String temporaryPassword,
            int expirationHours,
            String loginUrl);

    void sendEmailAddressChangedNotification(String previousEmail, String newEmail);

    void sendRegistrationVerificationCode(String toAddress, String firstName, String code, int expirationMinutes);
}
