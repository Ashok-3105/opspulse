package com.opspulse.service;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateServiceResponse(
        UUID id,
        String name,
        String integrationKey,
        OffsetDateTime createdAt
) {
}
