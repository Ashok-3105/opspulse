package com.opspulse.service;

import com.opspulse.organization.Organization;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="services")
public class MonitoredService {
    @Id
    @Column(name="id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY, optional = false)
    @JoinColumn(name="organization_id",nullable = false)
    private Organization organization;

    @Column(name="name", nullable = false, length=120)
    private String name;

    @Column(name="integration_key_hash", nullable = false, unique = true,length = 255)
    private String hashedKey;

    @Column(name="created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected MonitoredService(){}

    public MonitoredService(UUID id, Organization organization, String name, String hashedKey, OffsetDateTime createdAt) {
        this.id = id;
        this.organization = organization;
        this.name = name;
        this.hashedKey = hashedKey;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public String getName() {
        return name;
    }

    public String getHashedKey() {
        return hashedKey;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
