package com.example.AuthService.domain.valueobjects;

import java.util.UUID;

public record OrganizationId(UUID value) {
    public OrganizationId {
        if (value == null) {
            throw new IllegalArgumentException("Organization ID value cannot be null");
        }
    }

    public static OrganizationId generate() {
        return new OrganizationId(UUID.randomUUID());
    }

}
