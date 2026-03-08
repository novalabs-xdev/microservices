package com.example.AuthService.infrastructure.identity.keycloak;

import com.example.AuthService.domain.entities.User;
import com.example.AuthService.domain.exception.AuthenticationFailedException;
import com.example.AuthService.domain.exception.BadRequestException;
import com.example.AuthService.domain.exception.NotAuthorizedException;
import com.example.AuthService.domain.port.outbound.IdentityProviderPort;
import com.example.AuthService.domain.valueobjects.AuthToken;
import com.example.AuthService.domain.valueobjects.Email;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

@Slf4j
@Component
@RequiredArgsConstructor
public class KeycloakAdapter implements IdentityProviderPort {

    private final Keycloak keycloakAdmin; // Client configuré avec CLIENT_CREDENTIALS + manage-users
    private final ObjectMapper objectMapper;

    @Value("${keycloak.auth-server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    @Override
    public void createIdentity(User user, String password) {
        // 1. Préparation des identifiants (Credentials)
        UserRepresentation kcUser = getUserRepresentation(user, password);

        // 3. Appel de l'API Admin
        try (Response response = keycloakAdmin.realm(realm).users().create(kcUser)) {
            if (response.getStatus() == 403) {
                log.error("ERREUR 403 : Le client '{}' n'a pas le rôle 'manage-users' dans le realm-management.",
                        clientId);
                throw new RuntimeException("Droits insuffisants pour créer l'utilisateur dans Keycloak.");
            }

            if (response.getStatus() != 201) {
                log.error("Échec création Keycloak. Status: {} | Erreur: {}",
                        response.getStatus(), response.readEntity(String.class));
                throw new RuntimeException("Erreur lors de la création de l'identité IDP.");
            }

            // --- ÉTAPE CRITIQUE : Nettoyage des Required Actions héritées du Realm ---
            // Parfois, le Realm ajoute des actions par défaut (ex: UPDATE_PASSWORD) 
            // qui bloquent le login direct. On les efface explicitement pour cet utilisateur.
            try {
                // On récupère l'ID généré par Keycloak depuis le header Location
                String locationHeader = response.getHeaderString("Location");
                if (locationHeader != null) {
                    String kcInternalId = locationHeader.substring(locationHeader.lastIndexOf("/") + 1);
                    var userResource = keycloakAdmin.realm(realm).users().get(kcInternalId);
                    
                    UserRepresentation createdUser = userResource.toRepresentation();
                    createdUser.setRequiredActions(Collections.emptyList());
                    createdUser.setEmailVerified(true);
                    
                    // On s'assure que le mot de passe n'est plus marqué comme temporaire lors de l'update
                    if (createdUser.getCredentials() != null) {
                        createdUser.getCredentials().forEach(c -> c.setTemporary(false));
                    }
                    
                    userResource.update(createdUser);

                    // Forcer la réinitialisation du mot de passe
                    CredentialRepresentation cred = new CredentialRepresentation();
                    cred.setType(CredentialRepresentation.PASSWORD);
                    cred.setValue(password);
                    cred.setTemporary(false);
                    userResource.resetPassword(cred);

                    // Attribution d'un rôle par défaut du Realm
                    try {
                        var realmRoles = keycloakAdmin.realm(realm).roles().list();
                        var defaultRole = realmRoles.stream()
                            .filter(r -> r.getName().equalsIgnoreCase("offline_access") || 
                                         r.getName().equalsIgnoreCase("ROLE_USER") ||
                                         r.getName().equalsIgnoreCase("default-roles-" + realm))
                            .findFirst();
                        
                        if (defaultRole.isPresent()) {
                            userResource.roles().realmLevel().add(Collections.singletonList(defaultRole.get()));
                        } else if (!realmRoles.isEmpty()) {
                            userResource.roles().realmLevel().add(Collections.singletonList(realmRoles.get(0)));
                        }
                    } catch (Exception e) {
                        log.warn("Impossible d'assigner un rôle par défaut pour {} : {}", 
                            user.getEmail().getValue(), e.getMessage());
                    }

                    log.info("Identité créée et configurée avec succès dans Keycloak pour : {}", user.getEmail().getValue());
                }
            } catch (Exception e) {
                log.warn("Erreur post-création pour {} : {}", user.getEmail().getValue(), e.getMessage());
            }
        }
    }

    private static @NonNull UserRepresentation getUserRepresentation(User user, String password) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);

        // 2. Mapping vers la représentation Keycloak
        UserRepresentation kcUser = new UserRepresentation();
        kcUser.setUsername(user.getEmail().getValue());
        kcUser.setEmail(user.getEmail().getValue());
        kcUser.setFirstName(user.getFirstName());
        kcUser.setLastName(user.getLastName());
        kcUser.setEnabled(true);
        kcUser.setCredentials(Collections.singletonList(credential));
        kcUser.setEmailVerified(true);
        kcUser.setRequiredActions(Collections.emptyList());

        // On stocke l'ID de notre domaine pour la réconciliation future
        kcUser.singleAttribute("domain_user_id", user.getId().value().toString());
        return kcUser;
    }

    @Override
    public AuthToken authenticate(Email email, String password) {
        // On crée un client éphémère pour valider le mot de passe utilisateur (Resource
        // Owner Password Credentials)
        try {
            Keycloak userAuth = KeycloakBuilder.builder()
                    .serverUrl(serverUrl)
                    .realm(realm)
                    .grantType(OAuth2Constants.PASSWORD)
                    .clientId(clientId)
                    .clientSecret(clientSecret)
                    .username(email.getValue())
                    .password(password)
                    .scope(OAuth2Constants.OFFLINE_ACCESS)
                    .build();

            AccessTokenResponse response = userAuth.tokenManager().getAccessToken();
            userAuth.close(); // Fermeture manuelle après récupération du token

            return new AuthToken(
                    response.getToken(),
                    response.getRefreshToken(),
                    response.getExpiresIn(),
                    response.getTokenType());
        } catch (jakarta.ws.rs.NotAuthorizedException e) {
            log.warn("Identifiants invalides pour : {}", email.getValue());
            throw new NotAuthorizedException(String.format("Identifiants invalides pour [%s].", email.getValue()));

        } catch (jakarta.ws.rs.BadRequestException e) {
            String errorMsg = e.getResponse().readEntity(String.class);
            log.error("Erreur 400 (Bad Request) reçue de Keycloak pour : {}. Détails : {}", email.getValue(), errorMsg);
            throw new BadRequestException(String.format("Erreur Keycloak pour [%s] : %s", email.getValue(), errorMsg));

        } catch (Exception e) {
            log.warn("Échec d'authentification Keycloak pour : {} - Type Erreur : {} - Message : {}", 
                    email.getValue(), e.getClass().getName(), e.getMessage());
            throw new AuthenticationFailedException(email.getValue());
        }
    }

    @Override
    public AuthToken refreshToken(String refreshToken) {
        try {
            // Nettoyage : on enlève les éventuels guillemets autour du token
            String cleanToken = sanitizeToken(refreshToken);
            
            String baseUrl = serverUrl.endsWith("/") ? serverUrl.substring(0, serverUrl.length() - 1) : serverUrl;
            String tokenUrl = baseUrl + "/realms/" + realm + "/protocol/openid-connect/token";

            String form = "grant_type=refresh_token"
                    + "&client_id=" + urlEncode(clientId)
                    + "&client_secret=" + urlEncode(clientSecret)
                    + "&refresh_token=" + urlEncode(cleanToken)
                    + "&scope=openid";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(tokenUrl))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.error("Échec refresh token. Status: {} | Body: {}", response.statusCode(), response.body());
                if (response.statusCode() == 400 || response.statusCode() == 401) {
                    throw new NotAuthorizedException("Le refresh token est invalide, expiré ou la session n'est plus active.");
                }
                throw new AuthenticationFailedException("Le rafraîchissement du jeton a échoué.");
            }

            AccessTokenResponse tokenResponse = objectMapper.readValue(response.body(), AccessTokenResponse.class);
            return new AuthToken(
                    tokenResponse.getToken(),
                    tokenResponse.getRefreshToken(),
                    tokenResponse.getExpiresIn(),
                    tokenResponse.getTokenType());
        } catch (NotAuthorizedException | AuthenticationFailedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Échec du rafraîchissement du jeton : {}", e.getMessage());
            throw new AuthenticationFailedException("Erreur inattendue lors du rafraîchissement.");
        }
    }

    private static String sanitizeToken(String token) {
        if (token == null) return null;
        String clean = token.trim();
        if (clean.startsWith("\"") && clean.endsWith("\"")) {
            return clean.substring(1, clean.length() - 1);
        }
        return clean;
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @Override
    public void logout(String refreshToken) {
        // Déconnexion ciblée (session courante) via l'endpoint OAuth2
        try {
            String cleanToken = sanitizeToken(refreshToken);
            
            String baseUrl = serverUrl.endsWith("/") ? serverUrl.substring(0, serverUrl.length() - 1) : serverUrl;
            String logoutUrl = baseUrl + "/realms/" + realm + "/protocol/openid-connect/logout";

            log.debug("Appel logout Keycloak : {}", logoutUrl);

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("client_id", clientId);
            map.add("client_secret", clientSecret);
            map.add("refresh_token", cleanToken);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);

            restTemplate.postForEntity(logoutUrl, request, String.class);

        } catch (Exception e) {
            log.error("Erreur déconnexion Keycloak : {}", e.getMessage());
        }
    }
}
