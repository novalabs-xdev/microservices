package com.example.AuthService.infrastructure.persistence.adapters;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.example.AuthService.domain.entities.Organization;
import com.example.AuthService.domain.port.outbound.OrganizationRepository;
import com.example.AuthService.infrastructure.persistence.mappers.OrganizationMapper;
import com.example.AuthService.infrastructure.persistence.repositories.SpringDataOrganizationRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OrganizationRepositoryAdapter implements OrganizationRepository {

    private final SpringDataOrganizationRepository springRepository;

    @Override
    public void save(Organization organization) {
        springRepository.save(OrganizationMapper.toJpa(organization));
    }

    @Override
    public boolean existsByName(String name) {
        return springRepository.existsByName(name);
    }

    @Override
    public Optional<Organization> findById(UUID id) {
        return springRepository.findById(id).map(OrganizationMapper::toDomain);
    }

}
