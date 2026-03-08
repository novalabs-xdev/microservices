package com.example.AuthService.infrastructure.web.dto;

import java.time.LocalDateTime;

public record ErrorResponse(
        boolean success,
        String error,
        String code,
        LocalDateTime timestamp) {
}
