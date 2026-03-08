package com.example.AuthService.infrastructure.config;

import java.util.Collections;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class KeycloakInitializer {

    private final Keycloak keycloakMasterAdmin;

    @Value("${keycloak.realm}")
    private String targetRealm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        int maxRetries = 10;
        int delay = 5000; // 5 secondes
        int attempt = 0;

        while (attempt < maxRetries) {
            try {
                attempt++;
                var realmResource = keycloakMasterAdmin.realm(targetRealm);

                // Récupération des UUIDs nécessaires
                String clientUuid = realmResource.clients().findByClientId(clientId).get(0).getId();

                String realmMgmtUuid = realmResource.clients().findByClientId("realm-management").get(0).getId();

                // Récupération des rôles cibles
                var realmMgmtClient = realmResource.clients().get(realmMgmtUuid);
                
                RoleRepresentation manageUsersRole = realmMgmtClient.roles().get("manage-users").toRepresentation();
                RoleRepresentation viewUsersRole = realmMgmtClient.roles().get("view-users").toRepresentation();
                RoleRepresentation queryUsersRole = realmMgmtClient.roles().get("query-users").toRepresentation();

                // Correction du Type Mismatch : Passage de Representation à Resource
                UserRepresentation serviceAccountUser = realmResource.clients()
                        .get(clientUuid)
                        .getServiceAccountUser();

                UserResource serviceAccountResource = realmResource.users()
                        .get(serviceAccountUser.getId());

                // Assignation effective de plusieurs rôles pour éviter les 403
                serviceAccountResource.roles()
                        .clientLevel(realmMgmtUuid)
                        .add(java.util.List.of(manageUsersRole, viewUsersRole, queryUsersRole));

                log.info("✅ Permissions Keycloak configurées avec succès après {} tentative(s).", attempt);
                return; // Succès, on sort de la boucle

            } catch (Exception e) {
                if (attempt >= maxRetries) {
                    log.error("Échec auto-config Keycloak après {} tentatives : {}. Vérifiez que Keycloak est démarré et que le Realm '{}' existe.",
                            attempt, e.getMessage(), targetRealm);
                } else {
                    log.warn("Tentative {}/{} : Keycloak n'est pas encore prêt ({}) - Nouvelle tentative dans {}ms...", 
                            attempt, maxRetries, e.getMessage(), delay);
                    try {
                        Thread.sleep(delay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
    }
}