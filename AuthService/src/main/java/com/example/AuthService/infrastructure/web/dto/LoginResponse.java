package com.example.AuthService.infrastructure.web.dto;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        long expiresIn) {
}
