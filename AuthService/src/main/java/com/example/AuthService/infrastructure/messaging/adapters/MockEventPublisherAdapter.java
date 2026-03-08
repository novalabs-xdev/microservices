package com.example.AuthService.infrastructure.messaging.adapters;

import com.example.AuthService.domain.event.UserRegisteredEvent;
import com.example.AuthService.domain.port.outbound.DomainEventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Adaptateur de sortie temporaire pour simuler l'envoi vers un autre micro-service.
 * En production, on utiliserait RabbitTemplate (RabbitMQ) ou KafkaTemplate.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class MockEventPublisherAdapter implements DomainEventPublisherPort {

    @Override
    public void publishExternal(Object event) {
        // Simulation : On affiche simplement l'événement dans les logs
        // C'est ici que l'on ferait un rabbitTemplate.convertAndSend(...)

        log.info("🚀 [EVENT BUS] Événement expédié vers l'extérieur : {}", event.getClass().getSimpleName());
        
        // Exemple de ce qui serait envoyé au service de notification
        if (event instanceof UserRegisteredEvent userEvent) {
             log.info("📧 [NOTIF-QUEUE] Inscription de {} - Prêt pour le service Notification.", 
                      userEvent.getEmail().getValue());
        }
    }
}
