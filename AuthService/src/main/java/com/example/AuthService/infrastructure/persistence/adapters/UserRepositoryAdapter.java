package com.example.AuthService.infrastructure.persistence.adapters;

import com.example.AuthService.domain.entities.User;
import com.example.AuthService.domain.port.outbound.UserRepository;
import com.example.AuthService.domain.valueobjects.Email;
import com.example.AuthService.infrastructure.persistence.mappers.UserMapper;
import com.example.AuthService.infrastructure.persistence.repositories.SpringDataUserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository springRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public User save(User user) {
        // Domain -> JPA
        var jpaEntity = UserMapper.toJpa(user);
        var savedEntity = springRepository.save(jpaEntity);

        // Publication des événements de domaine
        user.getDomainEvents().forEach(eventPublisher::publishEvent);
        user.clearDomainEvents();

        // JPA -> Domain (pour renvoyer l'état synchronisé)
        return UserMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return springRepository.findByEmail(email.getValue())
                .map(UserMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return springRepository.existsByEmail(email.getValue());
    }

    @Override
    public Optional<User> findById(UUID id) {
        return springRepository.findById(id)
                .map(UserMapper::toDomain);
    }
}