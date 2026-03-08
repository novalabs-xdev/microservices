package com.example.AuthService.domain.port.outbound;

import com.example.AuthService.domain.exception.AuthenticationFailedException;
import com.example.AuthService.domain.entities.User;
import com.example.AuthService.domain.valueobjects.AuthToken;
import com.example.AuthService.domain.valueobjects.Email;

/**
 * Port de sortie pour l'interaction avec le fournisseur d'identité (Keycloak).
 * Définit les capacités d'authentification sans dépendre d'une bibliothèque
 * tierce.
 */
public interface IdentityProviderPort {
    /**
     * Crée un compte dans l'IDP.
     */
    void createIdentity(User user, String password);

    /**
     * Authentifie un utilisateur et retourne un jeton d'accès.
     * 
     * @throws AuthenticationFailedException si les identifiants sont invalides.
     */
    AuthToken authenticate(Email email, String password);

    /**
     * Rafraîchit un jeton d'accès expiré via un refresh token.
     */
    AuthToken refreshToken(String refreshToken);

    /**
     * Invalide la session de l'utilisateur dans l'IDP.
     * @param refreshToken Le refresh token pour une déconnexion ciblée, ou l'ID utilisateur pour une déconnexion globale.
     */
    void logout(String refreshToken);

}
