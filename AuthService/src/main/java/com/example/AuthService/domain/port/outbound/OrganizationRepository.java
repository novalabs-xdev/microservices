package com.example.AuthService.domain.port.outbound;

import java.util.Optional;
import java.util.UUID;

import com.example.AuthService.domain.entities.Organization;

/**
 * Port de sortie pour la gestion de la persistance des Organisations.
 */
public interface OrganizationRepository {

    /**
     * Sauvegarde ou met à jour une organisation.
     * 
     * @param organization L'entité organisation à persister.
     */
    void save(Organization organization);

    /**
     * Récupère une organisation par son identifiant unique.
     * 
     * @param id UUID de l'organisation.
     * @return Un Optional contenant l'organisation si trouvée.
     */
    Optional<Organization> findById(UUID id);

    /**
     * Vérifie si une organisation existe déjà avec ce nom.
     * Utile pour éviter les doublons lors de l'inscription B2B.
     * 
     * @param name Nom de l'organisation.
     * @return true si le nom est déjà pris.
     */
    boolean existsByName(String name);

}
