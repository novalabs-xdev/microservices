package com.example.AuthService.domain.port.outbound;

import java.util.Optional;
import java.util.UUID;

import com.example.AuthService.domain.entities.User;
import com.example.AuthService.domain.valueobjects.Email;

/**
 * Port de sortie pour la gestion du cycle de vie des utilisateurs.
 * Ce repository est responsable de la persistance de l'Aggregate Root User.
 */
public interface UserRepository {

    /**
     * Récupère un utilisateur via son identifiant unique immuable.
     * * @param id UUID de l'utilisateur.
     * 
     * @return Un Optional contenant l'agrégat User.
     */
    Optional<User> findById(UUID id);

    /**
     * Recherche un utilisateur par son adresse email.
     * Utilisé principalement lors des processus d'authentification.
     * * @param email Le Value Object Email de l'utilisateur.
     * 
     * @return Un Optional contenant l'agrégat User.
     */
    Optional<User> findByEmail(Email email);

    /**
     * Vérifie l'existence d'un compte avec cet email.
     * Règle métier critique pour l'unicité des comptes lors de l'inscription.
     * * @param email Le Value Object Email à vérifier.
     * 
     * @return true si l'email est déjà utilisé par un autre compte.
     */
    boolean existsByEmail(Email email);

    /**
     * Sauvegarde l'état actuel de l'utilisateur.
     * Doit persister l'intégralité de l'agrégat, y compris ses rôles
     * globaux et ses rôles par organisation.
     * * @param user L'agrégat User à persister.
     * 
     * @return L'instance de l'utilisateur persistée.
     */
    User save(User user);
}
