package com.example.AuthService.infrastructure.config;

import com.example.AuthService.domain.entities.Role;
import com.example.AuthService.domain.port.outbound.RoleRepository;
import com.example.AuthService.domain.valueobjects.Permission;
import com.example.AuthService.domain.valueobjects.RoleId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class RbacInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Vérification et initialisation du système RBAC...");

        // 1. Initialisation du ROLE_USER (Permissions basiques)
        ensureRoleExists("ROLE_USER", Set.of(
                new Permission("USER_READ"),
                new Permission("USER_UPDATE_SELF")));

        // 2. Initialisation du ROLE_ADMIN (Permissions étendues)
        ensureRoleExists("ROLE_ADMIN", Set.of(
                new Permission("USER_READ"),
                new Permission("USER_WRITE"),
                new Permission("USER_DELETE"),
                new Permission("ORG_MANAGE")));

        // 3. Initialisation du ORG_ADMIN (B2B) - rôle d'organisation
        ensureRoleExists("ORG_ADMIN", Set.of(
                new Permission("USER_READ"),
                new Permission("USER_WRITE"),
                new Permission("ORG_MANAGE")));

        log.info("Initialisation RBAC terminée.");
    }

    private void ensureRoleExists(String roleName, Set<Permission> permissions) {
        roleRepository.findByName(roleName).ifPresentOrElse(
                existingRole -> log.debug("Le rôle {} existe déjà.", roleName),
                () -> {
                    log.info("Création du rôle par défaut : {}", roleName);
                    Role newRole = new Role(RoleId.generate(), roleName);
                    permissions.forEach(newRole::addPermission);
                    roleRepository.save(newRole);
                });
    }
}
