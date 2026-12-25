package com.opspulse.organization;

import com.opspulse.common.exception.DuplicateResourceException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.UUID;

@Service
public class OrganizationService {
    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
            this.organizationRepository = organizationRepository;
    }

    @Transactional
    public OrganizationResponse createOrganization(CreateOrganizationRequest request) {
        String cleanName = request.name().trim();
        String slug = generateSlug(cleanName);

        if(organizationRepository.existsBySlug(slug)){
            throw new DuplicateResourceException("Organization with slug '"+slug+"' already exists");
        }
        Organization organization = new Organization(
                UUID.randomUUID(),
                cleanName,
                slug,
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        Organization saved = organizationRepository.save(organization);

        return new OrganizationResponse(
                saved.getId(),
                saved.getName(),
                saved.getSlug(),
                saved.getCreatedAt()
        );
    }

    private String generateSlug(String name){
        return name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+","-")
                .replaceAll("^-|-$","");
    }
}
