package com.example.AuthService.infrastructure.web.api;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.AuthService.infrastructure.web.dto.RegisterRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Contrat d'entrée pour les opérations liées à l'inscription des utilisateurs.
 * Situé dans l'infrastructure car lié au protocole HTTP/REST.
 */
@Tag(name = "User Management", description = "Endpoints pour la création et la gestion des comptes utilisateurs")
@RequestMapping("/api/v1/users")
public interface UserRegistrationApi {

    /**
     * Permet d'enregistrer un nouvel utilisateur (B2C ou B2B avec organisation).
     */
    @Operation(summary = "Enregistrer un nouvel utilisateur", description = "Crée un utilisateur dans la base de données locale (Hibernate) et synchronise l'identité avec Keycloak.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès", content = @Content(schema = @Schema(implementation = UUID.class))),
            @ApiResponse(responseCode = "400", description = "Données d'inscription invalides (email déjà utilisé, mot de passe trop court, etc.)"),
            @ApiResponse(responseCode = "500", description = "Erreur technique lors de la synchronisation avec l'Identity Provider (Keycloak)")
    })
    @PostMapping("/register")
    ResponseEntity<UUID> register(@Valid @RequestBody RegisterRequest request);
}