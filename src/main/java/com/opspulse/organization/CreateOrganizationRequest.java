package com.opspulse.organization;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrganizationRequest(
        @NotBlank(message = "Organization name must not be blank")
        @Size(max = 120, message = "Organization name must not exceed 120 characters")
        String name
) { }
