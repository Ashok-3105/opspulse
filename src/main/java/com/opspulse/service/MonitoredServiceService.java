package com.opspulse.service;

import com.opspulse.common.exception.DuplicateResourceException;
import com.opspulse.common.exception.ResourceNotFoundException;
import com.opspulse.organization.Organization;
import com.opspulse.organization.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class MonitoredServiceService {
    private final MonitoredServiceRepository monitoredServiceRepository;
    private final OrganizationRepository organizationRepository;

    public MonitoredServiceService(
            MonitoredServiceRepository monitoredServiceRepository,
            OrganizationRepository organizationRepository
    ){
        this.monitoredServiceRepository=monitoredServiceRepository;
        this.organizationRepository=organizationRepository;
    }

    @Transactional
    public CreateServiceResponse createService(String orgSlug, CreateServiceRequest request){
        String normalisedSlug = orgSlug.trim().toLowerCase(Locale.ROOT);
        Organization org = organizationRepository.findBySlug(normalisedSlug)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organization with slug '" + normalisedSlug + "' does not exist"
                ));

        String cleanName = request.name().trim();
        if (monitoredServiceRepository.existsByOrganizationIdAndNameIgnoreCase(org.getId(), cleanName)) {
            throw new DuplicateResourceException(
                    "Service '" + cleanName + "' already exists in organization '" + normalisedSlug + "'"
            );
        }

        String rawKey = "op_svc_" + UUID.randomUUID().toString().replace("-", "");
        String hashedKey = hashKey(rawKey);
        OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC);

        MonitoredService service = new MonitoredService(
                UUID.randomUUID(),
                org,
                cleanName,
                hashedKey,
                createdAt
        );

        MonitoredService saved = monitoredServiceRepository.save(service);
        return new CreateServiceResponse(saved.getId(), saved.getName(), rawKey, saved.getCreatedAt());
    }

    private String hashKey(String rawKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> listServices(String orgSlug) {
        String normalisedSlug = orgSlug.trim().toLowerCase(Locale.ROOT);
        Organization org = organizationRepository.findBySlug(normalisedSlug)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organization with slug '" + normalisedSlug + "' does not exist"
                ));

        return monitoredServiceRepository.findAllByOrganizationId(org.getId())
                .stream()
                .map(service -> new ServiceResponse(
                        service.getId(),
                        service.getName(),
                        service.getCreatedAt()
                ))
                .toList();
    }
}
