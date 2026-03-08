package com.example.AuthService.infrastructure.messaging.listeners;

import com.example.AuthService.domain.event.UserRegisteredEvent;
import com.example.AuthService.domain.event.PasswordChangedEvent;
import com.example.AuthService.domain.event.RoleAssignedEvent;
import com.example.AuthService.domain.port.outbound.DomainEventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Ce Listener intercepte les événements de domaine internes et les transmet 
 * au port de sortie pour être envoyés vers l'extérieur (ex: RabbitMQ).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MessagingDomainEventListener {

    private final DomainEventPublisherPort eventPublisherPort;

    @Async // On délègue de manière asynchrone pour ne pas bloquer le flux principal
    @EventListener
    public void onUserRegistered(UserRegisteredEvent event) {
        log.debug("Interception de l'inscription pour envoi externe : {}", event.getEmail().getValue());
        eventPublisherPort.publishExternal(event);
    }

    @Async
    @EventListener
    public void onPasswordChanged(PasswordChangedEvent event) {
        log.debug("Interception du changement de mot de passe pour envoi externe (ID: {})", event.getUserId().value());
        eventPublisherPort.publishExternal(event);
    }

    @Async
    @EventListener
    public void onRoleAssigned(RoleAssignedEvent event) {
        log.debug("Interception de l'attribution de rôle pour envoi externe (Rôle: {})", event.getRole().getName());
        eventPublisherPort.publishExternal(event);
    }
}
