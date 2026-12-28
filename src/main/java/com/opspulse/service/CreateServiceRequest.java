package com.opspulse.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Length;

public record CreateServiceRequest(
        @NotBlank(message="Please input the valid name")
        @Size(max=120)
        String name
) { }
