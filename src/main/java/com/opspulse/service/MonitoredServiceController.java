package com.opspulse.service;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RequestMapping("/api/v1/organizations/{slug}/services")
@RestController
public class MonitoredServiceController {
    private MonitoredServiceService monitoredServiceService;

    public MonitoredServiceController(MonitoredServiceService monitoredServiceService){
        this.monitoredServiceService=monitoredServiceService;
    }

    @PostMapping
    public ResponseEntity<CreateServiceResponse>
     createService(@PathVariable String slug, @Valid @RequestBody CreateServiceRequest request) {
        CreateServiceResponse serviceResponse = monitoredServiceService.createService(slug, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(serviceResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(serviceResponse);
    }

    @GetMapping
    public ResponseEntity<List<ServiceResponse>> listServices(@PathVariable String slug){
        return ResponseEntity.ok(monitoredServiceService.listServices(slug));
    }

}
