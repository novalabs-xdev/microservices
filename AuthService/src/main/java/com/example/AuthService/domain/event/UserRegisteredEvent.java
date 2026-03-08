package com.example.AuthService.domain.event;

import java.time.LocalDateTime;

import com.example.AuthService.domain.valueobjects.Email;
import com.example.AuthService.domain.valueobjects.UserId;

import lombok.Getter;

@Getter
public class UserRegisteredEvent {
    private final UserId userId;
    private final Email email;
    private final LocalDateTime occurredAt;

    public UserRegisteredEvent(UserId userId, Email email) {
        this.userId = userId;
        this.email = email;
        this.occurredAt = LocalDateTime.now();
    }
}
