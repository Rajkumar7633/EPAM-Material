package com.epam.edp.demo.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

/**
 * Stores a pending (unverified) registration until the user completes email verification.
 * TTL index on {@code expiresAt} auto-deletes stale records.
 */
@Document(collection = "pending_registrations")
public class PendingRegistration {

    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String firstName;
    private String lastName;

    /** 6-digit numeric code sent to the user's email. */
    private String code;

    /**
     * UUID token issued after the user enters the correct code.
     * Used as a one-time secret to authorise the "set password" step.
     */
    private String verificationToken;

    private boolean codeVerified = false;

    /** MongoDB TTL field – document is auto-removed after this instant. */
    @Indexed(expireAfterSeconds = 0)
    private Instant expiresAt;

    private Instant createdAt;

    protected PendingRegistration() {}

    public PendingRegistration(String email, String firstName, String lastName, String code, long validitySeconds) {
        this.id = UUID.randomUUID().toString();
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.code = code;
        this.codeVerified = false;
        this.createdAt = Instant.now();
        this.expiresAt = this.createdAt.plusSeconds(validitySeconds);
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    // ── getters / setters ──────────────────────────────────────────────────────

    public String getId()              { return id; }
    public String getEmail()           { return email; }
    public String getFirstName()       { return firstName; }
    public String getLastName()        { return lastName; }
    public String getCode()            { return code; }
    public String getVerificationToken() { return verificationToken; }
    public boolean isCodeVerified()    { return codeVerified; }
    public Instant getExpiresAt()      { return expiresAt; }
    public Instant getCreatedAt()      { return createdAt; }

    public void setCode(String code)                          { this.code = code; }
    public void setVerificationToken(String verificationToken){ this.verificationToken = verificationToken; }
    public void setCodeVerified(boolean codeVerified)         { this.codeVerified = codeVerified; }
    public void setExpiresAt(Instant expiresAt)               { this.expiresAt = expiresAt; }
}

