package com.example.AuthService.infrastructure.persistence.mappers;

import com.example.AuthService.domain.entities.User;
import com.example.AuthService.domain.valueobjects.*;
import com.example.AuthService.infrastructure.persistence.entities.UserJpaEntity;
import com.example.AuthService.infrastructure.persistence.entities.UserOrganizationRoleJpaEntity;

import java.util.stream.Collectors;

public class UserMapper {

    public static User toDomain(UserJpaEntity jpaEntity) {
        if (jpaEntity == null)
            return null;

        // 1. Reconstitution de l'état de base de l'agrégat
        User user = new User(
                new UserId(jpaEntity.getId()),
                new Email(jpaEntity.getEmail()),
                jpaEntity.getFirstName(),
                jpaEntity.getLastName(),
                new PasswordHash(jpaEntity.getPasswordHash()),
                jpaEntity.isActive(),
                jpaEntity.isEmailVerified(),
                jpaEntity.getFailedLoginAttempts(),
                jpaEntity.getAccountLockedUntil(),
                jpaEntity.getCreatedAt(),
                jpaEntity.getLastLoginAt());

        // 2. Mapping des rôles globaux (B2C)
        jpaEntity.getGlobalRoles().forEach(roleJpa -> user.addGlobalRole(RoleMapper.toDomain(roleJpa)));

        // 3. Mapping de l'entité de jointure vers la Map du Domaine (B2B)
        // On transforme la liste plate en structure de Map<UUID, Set<Role>>
        jpaEntity.getOrganizationRoles().forEach(orgRoleJpa -> {
            user.assignRoleToOrganization(
                    new OrganizationId(orgRoleJpa.getOrganizationId()),
                    RoleMapper.toDomain(orgRoleJpa.getRole()));
        });

        return user;
    }

    public static UserJpaEntity toJpa(User domain) {
        if (domain == null)
            return null;

        UserJpaEntity jpaEntity = new UserJpaEntity();
        jpaEntity.setId(domain.getId().value());
        jpaEntity.setEmail(domain.getEmail().getValue());
        jpaEntity.setFirstName(domain.getFirstName());
        jpaEntity.setLastName(domain.getLastName());
        jpaEntity.setPasswordHash(domain.getPasswordHash().getValue());
        jpaEntity.setActive(domain.isActive());
        jpaEntity.setEmailVerified(domain.isEmailVerified());
        jpaEntity.setFailedLoginAttempts(domain.getFailedLoginAttempts());
        jpaEntity.setAccountLockedUntil(domain.getAccountLockedUntil());
        jpaEntity.setCreatedAt(domain.getCreatedAt());
        jpaEntity.setLastLoginAt(domain.getLastLoginAt());

        // 4. Mapping des rôles globaux
        jpaEntity.setGlobalRoles(domain.getGlobalRoles().stream()
                .map(RoleMapper::toJpa)
                .collect(Collectors.toSet()));

        // 5. Mapping de la Map de Domaine vers le Set d'entités de jointure
        // On "aplatit" la Map pour créer les records de jointure
        jpaEntity.setOrganizationRoles(domain.getOrganizationRoles().entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .map(roleDomain -> {
                            UserOrganizationRoleJpaEntity joinEntity = new UserOrganizationRoleJpaEntity();
                            joinEntity.setUser(jpaEntity);
                            joinEntity.setOrganizationId(entry.getKey());
                            joinEntity.setRole(RoleMapper.toJpa(roleDomain));
                            return joinEntity;
                        }))
                .collect(Collectors.toSet()));

        return jpaEntity;
    }
}