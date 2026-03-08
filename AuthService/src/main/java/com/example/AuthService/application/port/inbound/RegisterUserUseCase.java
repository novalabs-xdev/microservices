package com.example.AuthService.application.port.inbound;

import java.util.Optional;

import com.example.AuthService.domain.valueobjects.UserId;

public interface RegisterUserUseCase {
    UserId register(RegisterCommand command);

    record RegisterCommand(
            String email,
            String firstName,
            String lastName,
            String rawPassword,
            Optional<String> organizationName // Présent = Cas B2B
    ) {
    }
}
