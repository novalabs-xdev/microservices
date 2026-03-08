package com.example.AuthService.infrastructure.web.config;

import com.example.AuthService.domain.exception.AccountLockedException;
import com.example.AuthService.domain.exception.AuthenticationFailedException;
import com.example.AuthService.domain.exception.BadRequestException;
import com.example.AuthService.domain.exception.DomainException;
import com.example.AuthService.domain.exception.NotAuthorizedException;
import com.example.AuthService.domain.exception.RoleNotFoundException;
import com.example.AuthService.domain.exception.UserAlreadyExistsException;
import com.example.AuthService.domain.exception.UserDisabledException;
import com.example.AuthService.domain.exception.UserNotFoundException;
import com.example.AuthService.infrastructure.web.dto.ErrorResponse;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                ex.getMessage(),
                "USER_CONFLICT",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                ex.getMessage(),
                "USER_NOT_FOUND",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AuthenticationFailedException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationFailed(AuthenticationFailedException ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                ex.getMessage(),
                "AUTH_FAILED",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(NotAuthorizedException.class)
    public ResponseEntity<ErrorResponse> handleNotAuthorized(NotAuthorizedException ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                ex.getMessage(),
                "NOT_AUTHORIZED",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                ex.getMessage(),
                "BAD_REQUEST",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ErrorResponse> handleAccountLocked(AccountLockedException ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                ex.getMessage(),
                "ACCOUNT_LOCKED",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.LOCKED);
    }

    @ExceptionHandler(UserDisabledException.class)
    public ResponseEntity<ErrorResponse> handleUserDisabled(UserDisabledException ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                ex.getMessage(),
                "USER_DISABLED",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRoleNotFound(RoleNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                ex.getMessage(),
                "ROLE_NOT_FOUND",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(DomainException ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                ex.getMessage(),
                "DOMAIN_ERROR",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        ErrorResponse error = new ErrorResponse(
                false,
                "Erreur interne",
                "INTERNAL_ERROR",
                LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // Ajoute ici les autres exceptions (RoleNotFound, etc.)
}
