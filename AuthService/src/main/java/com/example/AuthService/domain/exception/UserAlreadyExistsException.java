package com.example.AuthService.domain.exception;

public class UserAlreadyExistsException extends DomainException {
    public UserAlreadyExistsException(String email) {
        super("An account with email " + email + " already exists.");
    }

}
