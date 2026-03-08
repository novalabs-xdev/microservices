package com.example.AuthService.application.usecase;

import java.time.LocalDateTime;

import com.example.AuthService.application.port.inbound.LoginUseCase;
import com.example.AuthService.domain.entities.User;
import com.example.AuthService.domain.exception.UserNotFoundException;
import com.example.AuthService.domain.port.outbound.IdentityProviderPort;
import com.example.AuthService.domain.port.outbound.UserRepository;
import com.example.AuthService.domain.valueobjects.AuthToken;
import com.example.AuthService.domain.valueobjects.Email;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LoginService implements LoginUseCase {

    private final IdentityProviderPort identityProviderPort;
    private final UserRepository userRepository; // Pour vérifier l'état du compte et enregistrer les tentatives de
                                                 // connexion

    public LoginService(UserRepository userRepository, IdentityProviderPort identityProviderPort) {
        this.userRepository = userRepository;
        this.identityProviderPort = identityProviderPort;
    }

    @Override
    public AuthToken login(LoginCommand command) {
        // --- ÉTAPE 1 : Validation Métier ---
        Email email = new Email(command.email());

        // On récupère l'utilisateur pour vérifier son état (actif, non bloqué)
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email.getValue()));
        // --- ÉTAPE 2 : Vérification de l'état du compte ---
        // Logique de domaine : est-ce que le compte est verrouillé ?
        user.checkIfCanLogin();

        try {
            // --- ÉTAPE 3 : Appel de l'Identity Provider (Keycloak) ---
            // On délègue l'authentification réelle à Keycloak
            AuthToken token = identityProviderPort.authenticate(email, command.password());

            // --- ÉTAPE 4 : Mise à jour de l'Audit ---
            user.recordSuccessfulLogin(LocalDateTime.now());
            userRepository.save(user);

            return token;

        } catch (Exception e) {
            // --- ÉTAPE 5 : Gestion des échecs (Brute Force Protection) ---
            user.recordFailedLogin();
            userRepository.save(user);
            throw e; // On propage l'erreur d'authentification
        }
    }

    @Override
    public AuthToken refresh(String refreshToken) {
        // On délègue directement à l'IDP (Keycloak) via le port de sortie
        return identityProviderPort.refreshToken(refreshToken);
    }

    @Override
    public void logout(String refreshToken) {
        // L'ID attendu par l'adaptateur Keycloak est maintenant le refreshToken pour
        // une déconnexion ciblée.
        identityProviderPort.logout(refreshToken);
    }

}
