package com.opspulse.user;

import com.opspulse.organization.Organization;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="users")
public class User {

    @Id
    @Column(name="id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY,optional = false)
    @JoinColumn(name="organization_id", nullable = false)
    private Organization organization;

    @Column(name="email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name="password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name="role", nullable = false, length = 20)
    private UserRole role;

    @Column(name="created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected User(){}

    public User(UUID id, Organization organization, String email, String passwordHash, UserRole role, OffsetDateTime createdAt) {
        this.id = id;
        this.organization = organization;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
