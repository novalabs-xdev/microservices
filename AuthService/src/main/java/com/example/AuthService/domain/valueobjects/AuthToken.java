package com.example.AuthService.domain.valueobjects;

public record AuthToken(
        String accessToken,
        String refreshToken,
        Long expiresIn,
        String tokenType) {

}
