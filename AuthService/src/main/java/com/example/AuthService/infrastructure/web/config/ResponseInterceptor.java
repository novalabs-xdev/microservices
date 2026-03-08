package com.example.AuthService.infrastructure.web.config;

import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.example.AuthService.infrastructure.web.dto.ApiResponse;
import com.example.AuthService.infrastructure.web.dto.ErrorResponse;

@ControllerAdvice
public class ResponseInterceptor implements ResponseBodyAdvice<Object> {

    @Override
    public @Nullable Object beforeBodyWrite(Object body, MethodParameter returnType,
            MediaType selectedContentType, Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request, ServerHttpResponse response) {

        String path = request.getURI().getPath();
        if (path.startsWith("/v3/api-docs") || path.startsWith("/swagger-ui")) {
            return body;
        }

        // Si c'est déjà une ApiResponse ou une erreur gérée, on ne touche à rien
        if (body instanceof ApiResponse || body instanceof ErrorResponse) {
            return body;
        }

        // Ne pas wrapper les réponses binaires
        if (body instanceof byte[]) {
            return body;
        }

        // On enveloppe automatiquement la réponse
        return ApiResponse.success(body, "Opération réussie");
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true; // Intercepter toutes les réponses
    }

}
