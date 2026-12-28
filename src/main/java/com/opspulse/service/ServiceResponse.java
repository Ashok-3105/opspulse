package com.opspulse.service;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ServiceResponse(
        UUID id,
        String name,
        OffsetDateTime createdAt
) {
}
