package com.opspulse.organization;

import com.opspulse.common.exception.DuplicateResourceException;
import com.opspulse.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class OrganizationServiceTest {
    @Mock
    private OrganizationRepository organizationRepository;

    @InjectMocks
    private OrganizationService organizationService;

    @Test
    void getOrganizationBySlug_shouldThrowNotFound_whenSlugDoesNotExist(){
        when(organizationRepository.findBySlug("missing-slug")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,()->{
            organizationService.getOrganizationBySlug("missing-slug");
        });
    }

    @Test
    void createOrganization_shouldThrowDuplicateResourceException_whenSlugAlreadyExists(){
        CreateOrganizationRequest request = new CreateOrganizationRequest("Karix India");
        when(organizationRepository.existsBySlug("karix-india")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,()->
                organizationService.createOrganization(request));

        verify(organizationRepository,never()).save(any());
    }

    @Test
    void getOrganizationBySlug_shouldReturnOrganizationResponse_whenSlugExists(){
        Organization org = new Organization(UUID.randomUUID(),"Karix India","karix-india", OffsetDateTime.now(ZoneOffset.UTC));

        when(organizationRepository.findBySlug("karix-india")).thenReturn(Optional.of(org));

        OrganizationResponse response
                = organizationService.getOrganizationBySlug("karix-india");

        assertNotNull(response);
        assertEquals("karix-india",response.slug());
        assertEquals(org.getId(),response.id());
    }

    @Test
    void createOrganization_shouldSaveAndReturnResponse_whenSlugDoesNotExist(){
        CreateOrganizationRequest request = new CreateOrganizationRequest("Karix India");
        Organization savedOrg = new Organization(
                UUID.randomUUID(),
                "Karix India",
                "karix-india",
                OffsetDateTime.now(ZoneOffset.UTC)
        );
        when(organizationRepository.existsBySlug("karix-india")).thenReturn(false);
        when(organizationRepository.save(any(Organization.class))).thenReturn(savedOrg);
        OrganizationResponse response = organizationService.createOrganization(request);
        assertNotNull(response);
        assertEquals(savedOrg.getId(), response.id());
        assertEquals("Karix India", response.name());
        assertEquals("karix-india", response.slug());
        verify(organizationRepository).save(any(Organization.class));

    }
}
