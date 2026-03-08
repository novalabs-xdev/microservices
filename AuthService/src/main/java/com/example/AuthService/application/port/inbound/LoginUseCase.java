package com.example.AuthService.application.port.inbound;

import com.example.AuthService.domain.valueobjects.AuthToken;

public interface LoginUseCase {

    AuthToken login(LoginCommand command);

    AuthToken refresh(String refreshToken);

    void logout(String refreshToken);

    record LoginCommand(String email, String password) {

    }

}
