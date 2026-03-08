package com.example.AuthService.infrastructure.web.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.bind.annotation.RestController;

import com.example.AuthService.application.port.inbound.LoginUseCase;
import com.example.AuthService.application.port.inbound.LoginUseCase.LoginCommand;
import com.example.AuthService.domain.valueobjects.AuthToken;
import com.example.AuthService.infrastructure.web.api.AuthenticationApi;
import com.example.AuthService.infrastructure.web.dto.LoginRequest;
import com.example.AuthService.infrastructure.web.dto.LoginResponse;
import com.example.AuthService.infrastructure.web.dto.LogoutRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AuthController implements AuthenticationApi {

    private final LoginUseCase loginUseCase;
    private final JwtDecoder jwtDecoder;

    @Override
    public ResponseEntity<LoginResponse> login(LoginRequest request) {

        // 1. Transformation du DTO en Commande
        // d'application
        LoginCommand command = new LoginCommand(request.email(), request.password());
        // 2. Appel du Use Case
        AuthToken token = loginUseCase.login(command);

        // 3. Mapping du Value Object de domaine vers le DTO de sortie
        LoginResponse response = new LoginResponse(
                token.accessToken(),
                token.refreshToken(),
                token.expiresIn());

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<com.example.AuthService.infrastructure.web.dto.ApiResponse<String>> logout(LogoutRequest request) {
        loginUseCase.logout(request.refreshToken());
        return ResponseEntity.ok(com.example.AuthService.infrastructure.web.dto.ApiResponse.success("Déconnexion réussie", "Opération réussie"));
    }

    @Override
    public ResponseEntity<LoginResponse> refresh(String refreshToken) {
        AuthToken token = loginUseCase.refresh(refreshToken);
        return ResponseEntity.ok(mapToResponse(token));
    }

    // Helper pour respecter le DRY (Don't Repeat Yourself)
    private LoginResponse mapToResponse(AuthToken token) {
        return new LoginResponse(
                token.accessToken(),
                token.refreshToken(),
                token.expiresIn());
    }

}
