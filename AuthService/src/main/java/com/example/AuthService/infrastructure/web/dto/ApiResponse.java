package com.example.AuthService.infrastructure.web.dto;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        PaginationMetadata pagination // Sera null si non paginé
) {
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, message, data, null);
    }

    public record PaginationMetadata(
            int currentPage,
            int totalPages,
            long totalElements,
            int pageSize) {
    }
}