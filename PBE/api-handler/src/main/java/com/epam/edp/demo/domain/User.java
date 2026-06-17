package com.epam.edp.demo.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Document(collection = "users")
public class User {

    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String password;

    private String firstName;

    private String lastName;

    private Role role;

    private String phone;

    private String messengerLink;

    private String photoUrl;

    private AccountStatus accountStatus;

    private Instant createdAt;

    private Instant lastLoginAt;

    private boolean mustChangePassword;

    private Instant credentialExpiresAt;

    /** Tracks how the account was created: LOCAL, GOOGLE, or both (LOCAL_GOOGLE). */
    private String authProvider = "LOCAL";

    protected User() {
    }

    public User(String email, String password, String firstName, String lastName, Role role) {
        this.id = UUID.randomUUID().toString();
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.accountStatus = AccountStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return password;
    }

    public void setPasswordHash(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public String getMessengerLink() {
        return messengerLink;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String encodedPassword) {
        this.password = encodedPassword;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus == null ? AccountStatus.ACTIVE : accountStatus;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(Instant lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public String fullName() {
        return firstName + " " + lastName;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public Instant getCredentialExpiresAt() {
        return credentialExpiresAt;
    }

    public void setCredentialExpiresAt(Instant credentialExpiresAt) {
        this.credentialExpiresAt = credentialExpiresAt;
    }

    public boolean isInvitationExpired() {
        return mustChangePassword
                && credentialExpiresAt != null
                && Instant.now().isAfter(credentialExpiresAt);
    }

    public String getAuthProvider() {
        return authProvider;
    }

    public void setAuthProvider(String authProvider) {
        this.authProvider = authProvider;
    }

    /** Returns true if user signed up locally (has a usable password). */
    public boolean hasLocalPassword() {
        return authProvider != null && authProvider.contains("LOCAL");
    }

    /** Adds a provider to the existing authProvider string. */
    public void addProvider(String provider) {
        if (this.authProvider == null || this.authProvider.isEmpty()) {
            this.authProvider = provider;
        } else if (!this.authProvider.contains(provider)) {
            this.authProvider = this.authProvider + "_" + provider;
        }
    }
}
