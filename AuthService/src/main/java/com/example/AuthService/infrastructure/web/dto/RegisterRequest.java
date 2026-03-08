package com.example.AuthService.infrastructure.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "L'email est obligatoire") @Email(message = "Format d'email invalide") String email,

        @NotBlank(message = "Le prénom est obligatoire") String firstName,

        @NotBlank(message = "Le nom est obligatoire") String lastName,

        @NotBlank(message = "Le mot de passe est obligatoire") @Size(min = 8, message = "Le mot de passe doit faire au moins 8 caractères") String password,

        // Optionnel : nom de l'organisation à laquelle l'utilisateur souhaite
        // s'inscrire
        String organizationName) {

}
