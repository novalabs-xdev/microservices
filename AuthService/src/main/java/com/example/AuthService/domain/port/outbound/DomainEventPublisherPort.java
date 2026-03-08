package com.example.AuthService.domain.port.outbound;

/**
 * Port de sortie pour publier des événements vers l'extérieur (autres micro-services).
 * Utilisé pour notifier le service de Notification, Audit, etc.
 */
public interface DomainEventPublisherPort {
    /**
     * Publie un événement vers un système externe (RabbitMQ, Kafka, SNS, etc.).
     * @param event L'événement à publier (sera sérialisé).
     */
    void publishExternal(Object event);
}
