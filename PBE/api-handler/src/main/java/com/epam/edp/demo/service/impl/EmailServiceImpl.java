package com.epam.edp.demo.service.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

import com.epam.edp.demo.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private static final String EMAIL_VERIFICATION_SUBJECT = "Travel Agency - Verify your new email address";
    private static final String EMAIL_VERIFICATION_BODY_TEMPLATE = """
            <html>
            <body style="font-family: Arial, sans-serif; padding: 20px; color: #333;">
                <h2 style="color: #027EAC;">Email Verification</h2>
                <p>You have requested to change your email address on Travel Agency.</p>
                <p>Your verification token is:</p>
                <div style="background: #f4f4f4; padding: 15px; border-radius: 8px; font-size: 18px; font-weight: bold; letter-spacing: 1px; text-align: center; margin: 20px 0;">
                    %s
                </div>
                <p>This token is valid for <strong>24 hours</strong>.</p>
                <p style="color: #888; font-size: 12px;">If you did not request this change, please ignore this email.</p>
                <hr style="border: none; border-top: 1px solid #eee; margin-top: 30px;">
                <p style="color: #aaa; font-size: 11px;">Travel Agency &copy; 2026</p>
            </body>
            </html>
            """;

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@travel-agency.com}")
    private String fromAddress;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendReportEmail(
            String toAddress,
            String subject,
            String body,
            byte[] attachmentBytes,
            String attachmentName) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(toAddress);
            helper.setSubject(subject);
            helper.setText(body, false);
            helper.addAttachment(attachmentName, () -> new java.io.ByteArrayInputStream(attachmentBytes));
            mailSender.send(message);
            log.info("Weekly report sent to {}", toAddress);
        } catch (MessagingException e) {
            log.error("Failed to send report email to {}: {}", toAddress, e.getMessage(), e);
        }
    }

    @Override
    public void sendEmailVerificationEmail(String toAddress, String token) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(fromAddress, "Travel Agency");
            helper.setTo(toAddress);
            helper.setSubject(EMAIL_VERIFICATION_SUBJECT);
            helper.setText(String.format(EMAIL_VERIFICATION_BODY_TEMPLATE, token), true);
            mailSender.send(message);
            log.info("Email verification token sent to {}", toAddress);
        } catch (Exception e) {
            log.error("Failed to send verification email to {}: {}", toAddress, e.getMessage(), e);
            throw new RuntimeException("Failed to send verification email. Please try again later.", e);
        }
    }

    @Override
    public void sendPasswordResetEmail(String toAddress, String resetLink, int expirationMinutes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromAddress);
            helper.setTo(toAddress);
            helper.setSubject("Password Reset Request - Travel Agency");
            helper.setText(buildPasswordResetEmailHtml(resetLink, expirationMinutes), true);
            
            mailSender.send(message);
            log.info("Password reset email sent to {}", toAddress);
        } catch (MessagingException e) {
            log.error("Failed to send password reset email to {}: {}", toAddress, e.getMessage(), e);
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }

    @Override
    public void sendStaffInvitationEmail(
            String toAddress,
            String roleLabel,
            String temporaryPassword,
            int expirationHours,
            String loginUrl) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(toAddress);
            helper.setSubject("Travel Agency – Your " + roleLabel + " account");
            helper.setText(
                    buildStaffInvitationEmailHtml(
                            roleLabel, toAddress, temporaryPassword, expirationHours, loginUrl),
                    true);
            mailSender.send(message);
            log.info("Staff invitation email sent to {}", toAddress);
        } catch (MessagingException e) {
            log.error("Failed to send staff invitation email to {}: {}", toAddress, e.getMessage(), e);
            throw new RuntimeException("Failed to send invitation email", e);
        }
    }

    @Override
    public void sendEmailAddressChangedNotification(String previousEmail, String newEmail) {
        String body = String.format(
                """
                Hello,

                The email address on your Travel Agency account was updated.

                Previous email: %s
                New email: %s

                Use the new email address the next time you sign in.
                If you did not make this change, contact support immediately.
                """,
                previousEmail,
                newEmail);
        sendPlainNotification(previousEmail, "Travel Agency – Email address changed", body);
        sendPlainNotification(newEmail, "Travel Agency – Email address confirmed", body);
    }

    @Override
    public void sendRegistrationVerificationCode(String toAddress, String firstName, String code, int expirationMinutes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(fromAddress, "Travel Agency");
            helper.setTo(toAddress);
            helper.setSubject("Travel Agency – Your verification code");
            helper.setText(buildRegistrationCodeEmailHtml(firstName, code, expirationMinutes), true);
            mailSender.send(message);
            log.info("Registration verification code sent to {}", toAddress);
        } catch (Exception e) {
            log.error("Failed to send registration code to {}: {}", toAddress, e.getMessage(), e);
            throw new RuntimeException("Failed to send verification code. Please try again.", e);
        }
    }

    private String buildRegistrationCodeEmailHtml(String firstName, String code, int expirationMinutes) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; background-color: #f9f9f9;">
                <div style="background-color: #ffffff; border-radius: 12px; padding: 40px; border: 1px solid #e0e0e0;">
                    <div style="text-align: center; margin-bottom: 30px;">
                        <h1 style="color: #027EAC; margin: 0; font-size: 28px;">✈ Travel Agency</h1>
                    </div>
                    <h2 style="color: #1a365d; margin-bottom: 8px;">Verify your email address</h2>
                    <p style="color: #555;">Hi <strong>%s</strong>,</p>
                    <p style="color: #555;">Thank you for registering with Travel Agency! Please use the verification code below to confirm your email address and complete your registration.</p>
                    <div style="background: linear-gradient(135deg, #027EAC, #1a365d); padding: 30px; border-radius: 10px; text-align: center; margin: 30px 0;">
                        <p style="color: #ffffff; font-size: 14px; margin: 0 0 10px; text-transform: uppercase; letter-spacing: 2px; opacity: 0.8;">Your verification code</p>
                        <div style="font-size: 42px; font-weight: 800; color: #ffffff; letter-spacing: 10px; font-family: monospace;">%s</div>
                    </div>
                    <div style="background-color: #fef3c7; padding: 15px; border-radius: 8px; border-left: 4px solid #f59e0b; margin: 20px 0;">
                        <strong style="color: #92400e;">⚠ Important:</strong>
                        <ul style="margin: 8px 0 0; padding-left: 20px; color: #92400e;">
                            <li>This code expires in <strong>%d minutes</strong></li>
                            <li>Do not share this code with anyone</li>
                            <li>If you did not create an account, please ignore this email</li>
                        </ul>
                    </div>
                    <div style="text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #eee;">
                        <p style="color: #aaa; font-size: 12px; margin: 0;">© 2026 Travel Agency. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(firstName, code, expirationMinutes);
    }

    private void sendPlainNotification(String toAddress, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(toAddress);
            helper.setSubject(subject);
            helper.setText(body, false);
            mailSender.send(message);
            log.info("Notification email sent to {}", toAddress);
        } catch (MessagingException e) {
            log.error("Failed to send notification email to {}: {}", toAddress, e.getMessage(), e);
        }
    }

    private String buildStaffInvitationEmailHtml(
            String roleLabel,
            String email,
            String temporaryPassword,
            int expirationHours,
            String loginUrl) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        font-family: Arial, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        max-width: 600px;
                        margin: 0 auto;
                        padding: 20px;
                    }
                    .container {
                        background-color: #f9f9f9;
                        border-radius: 10px;
                        padding: 30px;
                        border: 1px solid #e0e0e0;
                    }
                    .header {
                        text-align: center;
                        margin-bottom: 30px;
                    }
                    .header h1 {
                        color: #027EAC;
                        margin: 0;
                    }
                    .content {
                        background-color: white;
                        padding: 25px;
                        border-radius: 8px;
                    }
                    .credentials {
                        background-color: #f4f4f4;
                        padding: 15px;
                        border-radius: 8px;
                        margin: 20px 0;
                    }
                    .button {
                        display: inline-block;
                        padding: 15px 30px;
                        background-color: #027EAC;
                        color: white !important;
                        text-decoration: none;
                        border-radius: 5px;
                        margin: 20px 0;
                        font-weight: bold;
                    }
                    .link-container {
                        text-align: center;
                        margin: 25px 0;
                    }
                    .warning {
                        background-color: #fef3c7;
                        padding: 15px;
                        border-radius: 5px;
                        border-left: 4px solid #f59e0b;
                        margin: 20px 0;
                    }
                    .footer {
                        text-align: center;
                        margin-top: 30px;
                        font-size: 12px;
                        color: #666;
                    }
                    .alternative-link {
                        word-break: break-all;
                        font-size: 12px;
                        color: #666;
                        margin-top: 15px;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Travel Agency</h1>
                    </div>
                    <div class="content">
                        <h2>Your %s account</h2>
                        <p>Hello,</p>
                        <p>You have been invited as a <strong>%s</strong> for Travel Agency.</p>
                        <div class="credentials">
                            <p><strong>Username (email):</strong> %s</p>
                            <p><strong>Temporary password:</strong> %s</p>
                        </div>
                        <p>Click the button below to sign in:</p>
                        <table role="presentation" cellspacing="0" cellpadding="0" border="0" align="center" style="margin: 25px auto;">
                            <tr>
                                <td align="center" bgcolor="#027EAC" style="border-radius: 5px;">
                                    <a href="%s" target="_blank" rel="noopener noreferrer"
                                       style="display: inline-block; padding: 15px 32px; font-family: Arial, sans-serif;
                                              font-size: 16px; font-weight: bold; color: #ffffff; text-decoration: none;
                                              border-radius: 5px; background-color: #027EAC;">
                                        Click here to log in
                                    </a>
                                </td>
                            </tr>
                        </table>
                        <div class="warning">
                            <strong>Important:</strong>
                            <ul style="margin: 10px 0; padding-left: 20px;">
                                <li>You must change your password after the first login</li>
                                <li>These credentials expire in <strong>%d hours</strong></li>
                            </ul>
                        </div>
                        <p>If the button does not work, copy and paste this link into your browser:</p>
                        <div class="alternative-link">
                            <a href="%s">%s</a>
                        </div>
                    </div>
                    <div class="footer">
                        <p>If you did not expect this email, please contact your administrator.</p>
                        <p>&copy; 2026 Travel Agency. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(roleLabel, roleLabel, email, temporaryPassword, loginUrl, expirationHours, loginUrl, loginUrl);
    }

    private String buildPasswordResetEmailHtml(String resetLink, int expirationMinutes) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        font-family: Arial, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        max-width: 600px;
                        margin: 0 auto;
                        padding: 20px;
                    }
                    .container {
                        background-color: #f9f9f9;
                        border-radius: 10px;
                        padding: 30px;
                        border: 1px solid #e0e0e0;
                    }
                    .header {
                        text-align: center;
                        margin-bottom: 30px;
                    }
                    .header h1 {
                        color: #2563eb;
                        margin: 0;
                    }
                    .content {
                        background-color: white;
                        padding: 25px;
                        border-radius: 8px;
                    }
                    .button {
                        display: inline-block;
                        padding: 15px 30px;
                        background-color: #2563eb;
                        color: white !important;
                        text-decoration: none;
                        border-radius: 5px;
                        margin: 20px 0;
                        font-weight: bold;
                    }
                    .button:hover {
                        background-color: #1d4ed8;
                    }
                    .link-container {
                        text-align: center;
                        margin: 25px 0;
                    }
                    .warning {
                        background-color: #fef3c7;
                        padding: 15px;
                        border-radius: 5px;
                        border-left: 4px solid #f59e0b;
                        margin: 20px 0;
                    }
                    .footer {
                        text-align: center;
                        margin-top: 30px;
                        font-size: 12px;
                        color: #666;
                    }
                    .alternative-link {
                        word-break: break-all;
                        font-size: 12px;
                        color: #666;
                        margin-top: 15px;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>🏖️ Travel Agency</h1>
                    </div>
                    <div class="content">
                        <h2>Password Reset Request</h2>
                        <p>Hello,</p>
                        <p>We received a request to reset your password for your Travel Agency account.</p>
                        <p>Click the button below to reset your password:</p>
                        
                        <div class="link-container">
                            <a href="%s" class="button">Reset Password</a>
                        </div>
                        
                        <div class="warning">
                            <strong>⚠️ Important:</strong>
                            <ul style="margin: 10px 0; padding-left: 20px;">
                                <li>This link will expire in <strong>%d minutes</strong></li>
                                <li>If you didn't request this reset, please ignore this email</li>
                                <li>Never share this link with anyone</li>
                            </ul>
                        </div>
                        
                        <p style="margin-top: 20px;">
                            If the button doesn't work, copy and paste this link into your browser:
                        </p>
                        <div class="alternative-link">
                            <code>%s</code>
                        </div>
                    </div>
                    <div class="footer">
                        <p>This is an automated email. Please do not reply.</p>
                        <p>&copy; 2026 Travel Agency. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(resetLink, expirationMinutes, resetLink);
    }
}
