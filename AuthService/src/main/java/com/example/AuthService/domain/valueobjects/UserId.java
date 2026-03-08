package com.example.AuthService.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) {
    public UserId {
        Objects.requireNonNull(value, "User ID value cannot be null");
    }

    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }

}