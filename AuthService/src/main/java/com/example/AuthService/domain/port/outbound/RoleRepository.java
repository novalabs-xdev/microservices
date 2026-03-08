package com.example.AuthService.domain.port.outbound;

import java.util.Optional;

import com.example.AuthService.domain.entities.Role;

/**
 * Port de sortie pour la persistance et la récupération des Rôles.
 * Ce repository permet de manipuler les définitions de rôles (RBAC)
 * et leurs permissions associées.
 */
public interface RoleRepository {

    /**
     * Recherche un rôle par son nom métier unique (ex: "ORG_ADMIN", "ROLE_USER").
     * Indispensable lors de l'inscription pour attribuer les droits par défaut.
     * * @param name Le nom technique du rôle.
     * 
     * @return Un Optional contenant le rôle complet avec ses permissions.
     */
    Optional<Role> findByName(String name);

    /**
     * Persiste ou met à jour une définition de rôle.
     * Utilisé principalement par les cas d'utilisation d'administration système.
     * * @param role L'entité Role à sauvegarder.
     */
    void save(Role role);
}
