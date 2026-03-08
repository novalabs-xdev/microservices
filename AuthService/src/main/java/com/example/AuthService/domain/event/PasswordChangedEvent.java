package com.example.AuthService.domain.event;

import java.time.LocalDateTime;

import com.example.AuthService.domain.valueobjects.UserId;

import lombok.Getter;

@Getter
public class PasswordChangedEvent {
    private final UserId userId;
    private final LocalDateTime occurredAt;

    public PasswordChangedEvent(UserId userId) {
        this.userId = userId;
        this.occurredAt = LocalDateTime.now();
    }
}
