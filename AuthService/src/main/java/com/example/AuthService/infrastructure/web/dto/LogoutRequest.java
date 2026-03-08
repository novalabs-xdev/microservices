package com.example.AuthService.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
        @NotBlank(message = "Le refresh token est obligatoire pour la déconnexion")
        String refreshToken) {
}
