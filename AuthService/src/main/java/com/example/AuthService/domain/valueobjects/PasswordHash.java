package com.example.AuthService.domain.valueobjects;

import java.util.Objects;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@EqualsAndHashCode
@Getter
public class PasswordHash {

    private final String value;

    public PasswordHash(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be blank");
        }
        this.value = Objects.requireNonNull(value, "Password hash cannot be null");
    }
}
