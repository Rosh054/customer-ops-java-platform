package com.customerops.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class CustomerDtos {
    private CustomerDtos() {}

    public record CustomerRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Email @Size(max = 180) String email,
            @Size(max = 40) String phone,
            @Size(max = 40) String status
    ) {}

    public record CustomerResponse(
            Long id,
            String name,
            String email,
            String phone,
            String status,
            Instant createdAt,
            Instant updatedAt
    ) {}
}
