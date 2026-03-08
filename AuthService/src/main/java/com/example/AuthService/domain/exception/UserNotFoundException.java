package com.example.AuthService.domain.exception;

public class UserNotFoundException extends DomainException {

    public UserNotFoundException(String identifier) {
        super(String.format("L'utilisateur avec l'identifiant [%s] est introuvable.", identifier));
    }

}
