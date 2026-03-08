package com.example.AuthService.infrastructure.persistence.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.AuthService.infrastructure.persistence.entities.OrganizationJpaEntity;

public interface SpringDataOrganizationRepository extends JpaRepository<OrganizationJpaEntity, UUID> {
    boolean existsByName(String name);

}
