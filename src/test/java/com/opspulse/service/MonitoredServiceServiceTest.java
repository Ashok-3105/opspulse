package com.opspulse.service;

import com.opspulse.common.exception.DuplicateResourceException;
import com.opspulse.common.exception.ResourceNotFoundException;
import com.opspulse.organization.Organization;
import com.opspulse.organization.OrganizationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MonitoredServiceServiceTest {
    @Mock
    private MonitoredServiceRepository monitoredServiceRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @InjectMocks
    private MonitoredServiceService monitoredServiceService;

    @Test
    void createService_shouldThrowNotFound_whenOrganizationDoesNotExist(){
        CreateServiceRequest request = new CreateServiceRequest("Payment Gateway");
        when(organizationRepository.findBySlug("does-not-know")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,()->
            monitoredServiceService.createService("does-not-know",request)
        );

        verify(monitoredServiceRepository, never()).save(any());
    }

    @Test
    void createService_shouldThrowDuplicate_whenServiceNameAlreadyExists(){
        Organization org = new Organization(UUID.randomUUID(),
                "Karix India",
                "karix-india",
                OffsetDateTime.now(ZoneOffset.UTC));

        CreateServiceRequest request = new CreateServiceRequest("Payment Gateway");

        when(organizationRepository.findBySlug("karix-india")).thenReturn(Optional.of(org));
        when(monitoredServiceRepository.existsByOrganizationIdAndNameIgnoreCase(org.getId(),"Payment Gateway")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,()->monitoredServiceService.createService("karix-india", request));

        verify(monitoredServiceRepository, never()).save(any());
    }

    @Test
    void createService_shouldSaveAndReturnResponseWithRawKey_whenValid(){
        Organization org = new Organization(UUID.randomUUID(),
                "Karix India",
                "karix-india",
                OffsetDateTime.now(ZoneOffset.UTC));
        CreateServiceRequest request = new CreateServiceRequest("Payment Gateway");

        MonitoredService savedService = new MonitoredService(
                UUID.randomUUID(),
                org,
                "Payment Gateway",
                "fake-sha256-hash",
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        when(organizationRepository.findBySlug("karix-india")).thenReturn(Optional.of(org));

        when(monitoredServiceRepository.existsByOrganizationIdAndNameIgnoreCase(
                org.getId(),"Payment Gateway")).thenReturn(false);

        when(monitoredServiceRepository.save(any(MonitoredService.class))).thenReturn(savedService);

        CreateServiceResponse response = monitoredServiceService.createService("karix-india", request);

        assertNotNull(response);
        assertEquals(savedService.getId(), response.id());
        assertEquals("Payment Gateway", response.name());
        assertNotNull(response.integrationKey());
        assertTrue(response.integrationKey().startsWith("op_svc_"));

        verify(monitoredServiceRepository).save(any(MonitoredService.class));
    }

    @Test
    void listServices_shouldReturnMappedServices_whenOrganizationExists(){
        Organization org = new Organization(UUID.randomUUID(),
                "Karix India",
                "karix-india",
                OffsetDateTime.now(ZoneOffset.UTC));

        when(organizationRepository.findBySlug("karix-india")).thenReturn(Optional.of(org));

        MonitoredService savedService = new MonitoredService(
                UUID.randomUUID(),
                org,
                "Payment Gateway",
                "fake-sha256-hash",
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        when(monitoredServiceRepository.findAllByOrganizationId(org.getId())).thenReturn(List.of(savedService));

        List<ServiceResponse> result = monitoredServiceService.listServices("karix-india");

        assertEquals(1,result.size());
        assertEquals(savedService.getId(),result.get(0).id());
        assertEquals(savedService.getName(),result.get(0).name());
    }
}
