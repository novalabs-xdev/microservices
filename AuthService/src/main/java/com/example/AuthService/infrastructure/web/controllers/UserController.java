package com.example.AuthService.infrastructure.web.controllers;

import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.example.AuthService.application.port.inbound.RegisterUserUseCase;
import com.example.AuthService.application.port.inbound.RegisterUserUseCase.RegisterCommand;
import com.example.AuthService.infrastructure.web.api.UserRegistrationApi;
import com.example.AuthService.infrastructure.web.dto.RegisterRequest;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class UserController implements UserRegistrationApi {

    // Injection de l'interface (Port) et non de l'implémentation (SOLID - DIP)
    private final RegisterUserUseCase registerUserUseCase;

    @Override
    public ResponseEntity<UUID> register(RegisterRequest request) {

        // 1. Transformation du DTO d'infrastructure en Commande d'application
        RegisterCommand command = new RegisterCommand(
                request.email(),
                request.firstName(),
                request.lastName(),
                request.password(),
                Optional.ofNullable(request.organizationName()));

        // 2. Appel du cas d'utilisation (Use Case)
        // Le service retournera l'UUID extrait du UserId (Value Object)
        UUID userId = registerUserUseCase.register(command).value();

        // 3. Réponse avec le code HTTP 201 Created
        return new ResponseEntity<>(userId, HttpStatus.CREATED);
    }

}
