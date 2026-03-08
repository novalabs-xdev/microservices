package com.example.AuthService.domain.exception;

public class NotAuthorizedException extends DomainException {
    public NotAuthorizedException(String message) {
        super(message);
    }

    public NotAuthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
