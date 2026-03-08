package com.example.AuthService.domain.valueobjects;

import lombok.Value;

@Value // Immutable, Equals/HashCode sur le nom, Getter
public class Permission {
    String name;

    public Permission(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Permission name cannot be blank");
        }
        this.name = name.toUpperCase();
    }
}