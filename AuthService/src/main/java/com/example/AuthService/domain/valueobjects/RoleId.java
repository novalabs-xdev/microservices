package com.example.AuthService.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

public record RoleId(UUID value) {
    public RoleId {
        Objects.requireNonNull(value, "Role ID value cannot be null");
    }

    public static RoleId generate() {
        return new RoleId(UUID.randomUUID());
    }
}