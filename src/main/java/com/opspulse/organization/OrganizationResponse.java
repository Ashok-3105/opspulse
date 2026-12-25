package com.opspulse.organization;

import org.springframework.web.bind.annotation.RequestMapping;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OrganizationResponse(UUID id, String name, String slug, OffsetDateTime createdAt) {
}
