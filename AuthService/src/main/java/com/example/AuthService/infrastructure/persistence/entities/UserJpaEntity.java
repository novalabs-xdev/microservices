package com.example.AuthService.infrastructure.persistence.entities;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserJpaEntity {

    @Id
    private UUID id;

    @Column(unique = true, nullable = false)
    private String email;

    private String firstName;
    private String lastName;

    @Column(nullable = false)
    private String passwordHash;

    // --- État et Sécurité ---
    private boolean active;
    private boolean emailVerified;
    private int failedLoginAttempts;
    private LocalDateTime accountLockedUntil;

    // --- Audit ---
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;

    // --- Rôles Globaux (B2C / Super Admin) ---
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_global_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<RoleJpaEntity> globalRoles = new HashSet<>();

    /**
     * Rôles par Organisation (B2B / Multi-tenancy)
     * Correction : Utilisation d'une relation OneToMany vers l'entité de jointure
     * pour éviter les limitations de mapping des Map<UUID, Set<Entity>>.
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<UserOrganizationRoleJpaEntity> organizationRoles = new HashSet<>();

}