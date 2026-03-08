package com.example.AuthService.domain.valueobjects;

import java.util.Objects;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class Email {
    private final String value;

    public Email(String value) {
        Objects.requireNonNull(value, "Email cannot be null");

        if (!value.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.value = value;
    }
}
