package com.example.AuthService.infrastructure.persistence.adapters;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.AuthService.domain.entities.Role;
import com.example.AuthService.domain.port.outbound.RoleRepository;
import com.example.AuthService.infrastructure.persistence.mappers.RoleMapper;
import com.example.AuthService.infrastructure.persistence.repositories.SpringDataRoleRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RoleRepositoryAdapter implements RoleRepository {

    private final SpringDataRoleRepository springRepository;

    @Override
    public Optional<Role> findByName(String name) {
        // Récupère l'entité JPA et la transforme en entité Domaine via le Mapper
        return springRepository.findByName(name)
                .map(RoleMapper::toDomain);
    }

    @Override
    public void save(Role role) {
        // Transforme l'entité Domaine en JPA pour la sauvegarde
        springRepository.save(RoleMapper.toJpa(role));
    }

}
