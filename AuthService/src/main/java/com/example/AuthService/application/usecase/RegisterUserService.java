package com.example.AuthService.application.usecase;

import com.example.AuthService.application.port.inbound.RegisterUserUseCase;
import com.example.AuthService.domain.entities.Organization;
import com.example.AuthService.domain.entities.Role;
import com.example.AuthService.domain.entities.User;
import com.example.AuthService.domain.exception.RoleNotFoundException;
import com.example.AuthService.domain.exception.UserAlreadyExistsException;
import com.example.AuthService.domain.port.outbound.IdentityProviderPort;
import com.example.AuthService.domain.port.outbound.OrganizationRepository;
import com.example.AuthService.domain.port.outbound.PasswordEncoder;
import com.example.AuthService.domain.port.outbound.RoleRepository;
import com.example.AuthService.domain.port.outbound.UserRepository;
import com.example.AuthService.domain.valueobjects.Email;
import com.example.AuthService.domain.valueobjects.PasswordHash;
import com.example.AuthService.domain.valueobjects.UserId;

/**
 * Orchestrateur de l'inscription utilisateur (B2B et B2C).
 * Ce service est pur : il ne dépend d'aucun framework technique.
 */

public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrganizationRepository organizationRepository; // Pour créer une organisation si besoin (B2B)
    private final RoleRepository roleRepository; // Pour récupérer les rôles existants
    private final IdentityProviderPort identityProviderPort; // Notre KeycloakAdapter

    public RegisterUserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            OrganizationRepository organizationRepository,
            RoleRepository roleRepository,
            IdentityProviderPort identityProviderPort) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.organizationRepository = organizationRepository;
        this.roleRepository = roleRepository;
        this.identityProviderPort = identityProviderPort;
    }

    @Override
    public UserId register(RegisterCommand command) {
        // --- ÉTAPE 1 : Validation de l'identité ---
        // Le Value Object Email valide lui-même son format (regex)
        Email email = new Email(command.email());

        // Vérification de l'unicité via le port de sortie
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(email.getValue());
        }

        // --- ÉTAPE 2 : Sécurisation du mot de passe ---
        // Transformation du mot de passe en clair vers un hash immuable
        String encodedPassword = passwordEncoder.encode(command.rawPassword());
        PasswordHash passwordHash = new PasswordHash(encodedPassword);

        // --- ÉTAPE 3 : Création de l'Aggregate Root ---
        // Utilisation de la Factory Method qui initialise l'audit et l'état
        User newUser = User.create(email, command.firstName(), command.lastName(), passwordHash);

        // --- ÉTAPE 4 : Gestion du type d'inscription (B2B vs B2C) ---
        if (command.organizationName().isPresent()) {
            handleB2BRegistration(newUser, command.organizationName().get());
        } else {
            handleB2CRegistration(newUser);
        }

        // --- ÉTAPE 5 : Persistance atomique ---
        // On sauvegarde l'utilisateur (les rôles et liens d'org sont portés par
        // l'agrégat)
        userRepository.save(newUser);

        // 5. Création de l'identité dans Keycloak (Port de sortie)
        // On envoie le mot de passe en clair au port, l'adaptateur gère la sécurité
        identityProviderPort.createIdentity(newUser, command.rawPassword());

        return newUser.getId();

    }

    /**
     * Cas B2B : Création d'une organisation et attribution du rôle ADMIN.
     */
    private void handleB2BRegistration(User user, String orgName) {
        // Création de l'entité Organization
        Organization organization = Organization.create(orgName);

        // Persistance de l'organisation
        organizationRepository.save(organization);

        // Récupération du rôle "ORG_ADMIN" configuré en système
        Role adminRole = roleRepository.findByName("ORG_ADMIN")
                .orElseThrow(() -> new RoleNotFoundException("ORG_ADMIN"));

        // Liaison métier dans l'agrégat User
        user.assignRoleToOrganization(organization.getId(), adminRole);
    }

    /**
     * Cas B2C : Attribution du rôle USER par défaut.
     */
    private void handleB2CRegistration(User user) {
        Role defaultRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RoleNotFoundException("ROLE_USER"));

        user.addGlobalRole(defaultRole);
    }

}
