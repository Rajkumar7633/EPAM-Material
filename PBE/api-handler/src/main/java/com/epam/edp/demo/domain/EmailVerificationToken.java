package com.epam.edp.demo.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Document(collection = "email_verification_tokens")
public class EmailVerificationToken {

    @Id
    private String id;

    private String userId;

    private String pendingEmail;

    @Indexed(unique = true)
    private String token;

    private Instant expiresAt;

    private Instant createdAt;

    protected EmailVerificationToken() {
    }

    public EmailVerificationToken(String userId, String pendingEmail, long validitySeconds) {
        this.id = UUID.randomUUID().toString();
        this.userId = userId;
        this.pendingEmail = pendingEmail;
        this.token = UUID.randomUUID().toString();
        this.createdAt = Instant.now();
        this.expiresAt = this.createdAt.plusSeconds(validitySeconds);
    }

    public String getId() { return id; }

    public String getUserId() { return userId; }

    public String getPendingEmail() { return pendingEmail; }

    public String getToken() { return token; }

    public Instant getExpiresAt() { return expiresAt; }

    public Instant getCreatedAt() { return createdAt; }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}
