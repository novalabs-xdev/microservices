package com.example.AuthService.domain.exception;

import java.time.LocalDateTime;

public class AccountLockedException extends DomainException {

    public AccountLockedException(String email) {
        super(String.format(
                "Le compte avec l'email [%s] est verrouillé en raison de trop nombreuses tentatives de connexion échouées.",
                email));
    }

    public AccountLockedException(String email, LocalDateTime lockedUntil) {
        super(String.format("Le compte %s est verrouillé jusqu'à %s", email, lockedUntil));
    }

}
