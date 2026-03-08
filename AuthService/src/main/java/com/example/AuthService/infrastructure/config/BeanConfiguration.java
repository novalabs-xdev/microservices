package com.example.AuthService.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.AuthService.application.port.inbound.LoginUseCase;
import com.example.AuthService.application.port.inbound.RegisterUserUseCase;
import com.example.AuthService.application.usecase.LoginService;
import com.example.AuthService.application.usecase.RegisterUserService;
import com.example.AuthService.domain.port.outbound.IdentityProviderPort;
import com.example.AuthService.domain.port.outbound.OrganizationRepository;
import com.example.AuthService.domain.port.outbound.PasswordEncoder;
import com.example.AuthService.domain.port.outbound.RoleRepository;
import com.example.AuthService.domain.port.outbound.UserRepository;

@Configuration
public class BeanConfiguration {
    @Bean
    public RegisterUserUseCase registerUserUseCase(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            OrganizationRepository organizationRepository,
            RoleRepository roleRepository,
            IdentityProviderPort identityProviderPort) {

        // On instancie manuellement le service métier
        return new RegisterUserService(
                userRepository,
                passwordEncoder,
                organizationRepository,
                roleRepository,
                identityProviderPort);
    }

    @Bean
    public LoginUseCase loginUseCase(UserRepository userRepository, IdentityProviderPort identityProviderPort) {
        return new LoginService(userRepository, identityProviderPort);
    }

}
