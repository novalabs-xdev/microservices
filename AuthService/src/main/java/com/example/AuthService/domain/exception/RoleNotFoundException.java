package com.example.AuthService.domain.exception;

public class RoleNotFoundException extends DomainException {
    public RoleNotFoundException(String roleName) {
        super("Required role not found in system: " + roleName);
    }

}
