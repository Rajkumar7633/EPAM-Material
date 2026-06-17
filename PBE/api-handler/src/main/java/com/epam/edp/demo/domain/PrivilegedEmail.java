package com.epam.edp.demo.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

/**
 * Pre-defined privileged emails maintained in MongoDB (Travel Agent / future Admin lists).
 */
@Document(collection = "privileged_emails")
public class PrivilegedEmail {

    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private PrivilegeType privilegeType;

    private Instant createdAt;

    protected PrivilegedEmail() {
    }

    public PrivilegedEmail(String email, PrivilegeType privilegeType) {
        this.id = UUID.randomUUID().toString();
        this.email = email == null ? null : email.trim().toLowerCase();
        this.privilegeType = privilegeType;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public PrivilegeType getPrivilegeType() {
        return privilegeType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
