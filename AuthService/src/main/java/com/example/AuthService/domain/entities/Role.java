package com.example.AuthService.domain.entities;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.example.AuthService.domain.valueobjects.Permission;
import com.example.AuthService.domain.valueobjects.RoleId;

import lombok.Getter;

@Getter

public class Role {

    private final RoleId id;
    private final String name;
    private final Set<Permission> permissions = new HashSet<>();

    public Role(RoleId id, String name) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
    }
    // ----- Gestion des Permissions -----

    public void addPermission(Permission permission) {
        this.permissions.add(Objects.requireNonNull(permission));
    }

    public void removePermission(Permission permission) {
        this.permissions.remove(permission);
    }

    /**
     * Retourne une vue immuable des permissions pour protéger l'encapsulation.
     */
    public Set<Permission> getPermissions() {
        return Collections.unmodifiableSet(permissions);
    }

    public boolean hasPermission(Permission permission) {
        return permissions.contains(permission);
    }

    // equals et hashCode basés sur l'ID pour garantir l'identité de l'entité

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Role role))
            return false;
        return Objects.equals(id, role.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
