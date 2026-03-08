package com.example.AuthService.domain.entities;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.example.AuthService.domain.exception.AccountLockedException;
import com.example.AuthService.domain.exception.UserDisabledException;
import com.example.AuthService.domain.valueobjects.Email;
import com.example.AuthService.domain.valueobjects.OrganizationId;
import com.example.AuthService.domain.valueobjects.PasswordHash;
import com.example.AuthService.domain.valueobjects.Permission;
import com.example.AuthService.domain.valueobjects.UserId;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
/**
 * L'égalité d'une entité repose uniquement sur son identifiant.
 * En DDD, une entité est définie par son identité et non par ses attributs.
 * Deux instances de User sont considérées égales si elles partagent le même id.
 */
@EqualsAndHashCode(of = "id")
public class User {
    private final UserId id;
    private Email email;
    private String firstName;
    private String lastName;
    private PasswordHash passwordHash;

    // État du compte
    private boolean active;
    private boolean emailVerified;
    private int failedLoginAttempts;
    private LocalDateTime accountLockedUntil;

    // Audit
    private final LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;

    private final Set<Role> globalRoles = new HashSet<>();
    private final Map<UUID, Set<Role>> organizationRoles = new HashMap<>();

    private final Set<Object> domainEvents = new HashSet<>();

    public User(UserId id, Email email, String firstName, String lastName, PasswordHash passwordHash, boolean active,
            boolean emailVerified, int failedLoginAttempts, LocalDateTime accountLockedUntil,
            LocalDateTime createdAt, LocalDateTime lastLoginAt) {
        this.id = Objects.requireNonNull(id);
        this.email = Objects.requireNonNull(email);
        this.firstName = firstName;
        this.lastName = lastName;
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.active = active;
        this.emailVerified = emailVerified;
        this.failedLoginAttempts = failedLoginAttempts;
        this.accountLockedUntil = accountLockedUntil;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.lastLoginAt = lastLoginAt;
    }

    public Set<Object> getDomainEvents() {
        return Collections.unmodifiableSet(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    private void addDomainEvent(Object event) {
        domainEvents.add(event);
    }

    // ----- Logique Métier de Sécurité -----

    /**
     * Aligne le nom avec l'appel du LoginService pour le succès.
     * Réinitialise les compteurs de sécurité.
     */
    public void recordSuccessfulLogin(LocalDateTime loginTime) {
        if (!active) {
            throw new UserDisabledException("Le compte est désactivé.");
        }
        this.failedLoginAttempts = 0;
        this.accountLockedUntil = null;
        this.lastLoginAt = loginTime;
    }

    public void recordFailedLogin() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) {
            this.accountLockedUntil = LocalDateTime.now().plusMinutes(15);
        }
    }

    public boolean isLocked() {
        if (accountLockedUntil == null)
            return false;
        return accountLockedUntil.isAfter(LocalDateTime.now());
    }

    public static User create(Email email, String firstName, String lastName, PasswordHash passwordHash) {
        User user = new User(UserId.generate(), email, firstName, lastName, passwordHash, true, false, 0, null, LocalDateTime.now(), null);
        user.addDomainEvent(new com.example.AuthService.domain.event.UserRegisteredEvent(user.getId(), user.getEmail()));
        return user;
    }

    public void changePassword(PasswordHash newPassword) {
        this.passwordHash = Objects.requireNonNull(newPassword, "New password cannot be null");
        addDomainEvent(new com.example.AuthService.domain.event.PasswordChangedEvent(this.id));
    }

    // ----- Gestion des Rôles et Permissions -----

    public void addGlobalRole(Role role) {
        globalRoles.add(Objects.requireNonNull(role));
        addDomainEvent(new com.example.AuthService.domain.event.RoleAssignedEvent(this.id, role));
    }

    public void assignRoleToOrganization(OrganizationId organizationId, Role role) {
        organizationRoles
                .computeIfAbsent(organizationId.value(), id -> new HashSet<>())
                .add(Objects.requireNonNull(role));
        addDomainEvent(new com.example.AuthService.domain.event.RoleAssignedEvent(this.id, role));
    }

    public boolean hasGlobalRole(Role role) {
        return globalRoles.contains(role);
    }

    public Set<Role> getGlobalRoles() {
        return Set.copyOf(globalRoles);
    }

    public boolean hasRoleInOrganization(UUID organizationId, Role role) {
        return organizationRoles
                .getOrDefault(organizationId, Set.of())
                .contains(role);
    }

    public Map<UUID, Set<Role>> getOrganizationRoles() {
        return organizationRoles.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> Set.copyOf(entry.getValue())));
    }

    public boolean hasPermission(Permission permission) {
        Objects.requireNonNull(permission, "Permission cannot be null");

        // Vérification globale
        for (Role role : globalRoles) {
            if (role.hasPermission(permission)) {
                return true;
            }
        }

        // Vérification dans toutes les organisations
        for (Set<Role> roles : organizationRoles.values()) {
            for (Role role : roles) {
                if (role.hasPermission(permission)) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean hasPermissionInOrganization(UUID organizationId,
            Permission permission) {

        Objects.requireNonNull(permission);
        Objects.requireNonNull(organizationId);

        Set<Role> roles = organizationRoles.getOrDefault(organizationId, Set.of());

        for (Role role : roles) {
            if (role.hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }

    public void checkIfCanLogin() {
        if (!active) {
            throw new UserDisabledException("Le compte est désactivé.");
        }
        if (isLocked()) {
            throw new AccountLockedException(
                    this.email.getValue(),
                    this.accountLockedUntil);
        }
    }



}
