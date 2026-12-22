package com.opspulse.incident;

import com.opspulse.organization.Organization;
import com.opspulse.service.MonitoredService;
import com.opspulse.user.User;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="incidents")
public class Incident {
    @Id
    @Column(name="id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY,optional = false)
    @JoinColumn(name="organization_id",nullable = false,updatable = false)
    private Organization organization;

    @ManyToOne(fetch=FetchType.LAZY, optional = false)
    @JoinColumn(name="service_id",updatable = false, nullable = false)
    private MonitoredService monitoredService;

    @Column(name="title", updatable = false, nullable = false, length = 255)
    private String incidentTitle;

    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable = false, length = 20)
    private IncidentStatus incidentStatus;

    @Column(name="dedup_key", nullable = false, length = 255)
    private String deduplicateKey;

    @ManyToOne(fetch=FetchType.LAZY, optional = true)
    @JoinColumn(name="acknowledged_by", nullable = true)
    private User acknowledgedBy;

    @Column(name="created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name="updated_at",nullable = false)
    private OffsetDateTime updatedAt;

    protected Incident(){}

    public Incident(UUID id, Organization organization, MonitoredService monitoredService, String incidentTitle, IncidentStatus incidentStatus, String deduplicateKey, User acknowledgedBy, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.id = id;
        this.organization = organization;
        this.monitoredService = monitoredService;
        this.incidentTitle = incidentTitle;
        this.incidentStatus = incidentStatus;
        this.deduplicateKey = deduplicateKey;
        this.acknowledgedBy = acknowledgedBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public MonitoredService getMonitoredService() {
        return monitoredService;
    }

    public String getIncidentTitle() {
        return incidentTitle;
    }

    public IncidentStatus getIncidentStatus() {
        return incidentStatus;
    }

    public String getDeduplicateKey() {
        return deduplicateKey;
    }

    public User getAcknowledgedBy() {
        return acknowledgedBy;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
