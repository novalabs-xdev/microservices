package com.example.AuthService.domain.entities;

import java.time.LocalDateTime;
import java.util.Objects;

import com.example.AuthService.domain.valueobjects.OrganizationId;

import lombok.Getter;

@Getter
public class Organization {

    private final OrganizationId id;
    private String name;
    private boolean active;
    private final LocalDateTime createdAt;

    public Organization(OrganizationId id, String name, boolean active, LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id, "Organization ID is required");
        this.setName(name); // Utilise le setter pour la validation
        this.active = active;
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    /**
     * Factory method pour la création d'une nouvelle organisation.
     */
    public static Organization create(String name) {
        return new Organization(
                OrganizationId.generate(),
                name,
                true,
                LocalDateTime.now());
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Organization name cannot be empty");
        }
        this.name = name;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Organization that))
            return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
