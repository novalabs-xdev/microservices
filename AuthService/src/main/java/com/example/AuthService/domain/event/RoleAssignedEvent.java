package com.example.AuthService.domain.event;

import java.time.LocalDateTime;

import com.example.AuthService.domain.entities.Role;
import com.example.AuthService.domain.valueobjects.UserId;

import lombok.Getter;

@Getter
public class RoleAssignedEvent {
    private final UserId userId;
    private final Role role;
    private final LocalDateTime occurredAt;

    public RoleAssignedEvent(UserId userId, Role role) {
        this.userId = userId;
        this.role = role;
        this.occurredAt = LocalDateTime.now();
    }
}
