package com.example.AuthService.domain.exception;

public class AuthenticationFailedException extends DomainException {

    public AuthenticationFailedException(String email) {
        super(String.format("L'authentification a échoué pour l'email [%s].", email));
    }

    public AuthenticationFailedException(String email, String details) {
        super(String.format("L'authentification a échoué pour [%s] : %s", email, details));
    }

    public AuthenticationFailedException(String message, Throwable cause) {
        super(message, cause);
    }

}
