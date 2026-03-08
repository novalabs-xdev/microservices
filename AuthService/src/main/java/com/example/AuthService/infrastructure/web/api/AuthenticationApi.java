package com.example.AuthService.infrastructure.web.api;

import com.example.AuthService.infrastructure.web.dto.ApiResponse;
import com.example.AuthService.infrastructure.web.dto.LoginRequest;
import com.example.AuthService.infrastructure.web.dto.LoginResponse;
import com.example.AuthService.infrastructure.web.dto.LogoutRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "Gestion du cycle de vie des jetons (Login, Logout, Refresh)")
@RequestMapping("/api/v1/auth")
public interface AuthenticationApi {

    @Operation(summary = "Authentifier un utilisateur", description = "Vérifie les identifiants dans Keycloak et retourne un Access Token ainsi qu'un Refresh Token.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Authentification réussie", content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Identifiants invalides ou compte bloqué"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Format de requête invalide (Email malformé ou champ manquant)")
    })
    @PostMapping("/login")
    ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request);

    @Operation(summary = "Déconnecter un utilisateur", description = "Invalide la session actuelle de l'utilisateur dans Keycloak via le token de rafraîchissement.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Déconnexion réussie"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Refresh Token manquant ou invalide")
    })
    @PostMapping("/logout")
    ResponseEntity<com.example.AuthService.infrastructure.web.dto.ApiResponse<String>> logout(@Valid @RequestBody LogoutRequest request);

    @Operation(summary = "Rafraîchir le token d'accès", description = "Utilise un Refresh Token valide pour obtenir un nouvel Access Token sans demander de mot de passe.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Nouveaux jetons générés"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Refresh Token invalide ou expiré")
    })
    @PostMapping("/refresh")
    ResponseEntity<LoginResponse> refresh(
            @Parameter(description = "Le refresh token précédemment obtenu", required = true) @RequestParam("refresh_token") String refreshToken);
}