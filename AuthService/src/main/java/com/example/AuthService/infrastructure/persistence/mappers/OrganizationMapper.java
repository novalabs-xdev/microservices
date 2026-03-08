package com.example.AuthService.infrastructure.persistence.mappers;

import com.example.AuthService.domain.entities.Organization;
import com.example.AuthService.domain.valueobjects.OrganizationId;
import com.example.AuthService.infrastructure.persistence.entities.OrganizationJpaEntity;

public class OrganizationMapper {

    public static Organization toDomain(OrganizationJpaEntity jpaEntity) {
        if (jpaEntity == null)
            return null;

        // On utilise le constructeur complet de l'entité domaine
        return new Organization(
                new OrganizationId(jpaEntity.getId()),
                jpaEntity.getName(),
                jpaEntity.isActive(),
                jpaEntity.getCreatedAt());
    }

    public static OrganizationJpaEntity toJpa(Organization domain) {
        if (domain == null)
            return null;

        return new OrganizationJpaEntity(
                domain.getId().value(),
                domain.getName(),
                domain.isActive(),
                domain.getCreatedAt());
    }
}