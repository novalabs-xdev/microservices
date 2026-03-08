package com.example.AuthService.domain.exception;

public class UserDisabledException extends RuntimeException {
    public UserDisabledException() {
        super("User account is disabled.");
    }

    public UserDisabledException(String message) {
        super(message);
    }

}
