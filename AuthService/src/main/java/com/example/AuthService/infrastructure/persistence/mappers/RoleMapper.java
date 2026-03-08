package com.example.AuthService.infrastructure.persistence.mappers;

import com.example.AuthService.domain.entities.Role;
import com.example.AuthService.domain.valueobjects.Permission;
import com.example.AuthService.domain.valueobjects.RoleId;
import com.example.AuthService.infrastructure.persistence.entities.RoleJpaEntity;

import java.util.stream.Collectors;

public class RoleMapper {

    public static Role toDomain(RoleJpaEntity jpaEntity) {
        if (jpaEntity == null)
            return null;

        Role role = new Role(new RoleId(jpaEntity.getId()), jpaEntity.getName());
        jpaEntity.getPermissions().forEach(p -> role.addPermission(new Permission(p)));
        return role;
    }

    public static RoleJpaEntity toJpa(Role domainEntity) {
        if (domainEntity == null)
            return null;

        return new RoleJpaEntity(
                domainEntity.getId().value(),
                domainEntity.getName(),
                domainEntity.getPermissions().stream()
                        .map(Permission::getName)
                        .collect(Collectors.toSet()));
    }
}