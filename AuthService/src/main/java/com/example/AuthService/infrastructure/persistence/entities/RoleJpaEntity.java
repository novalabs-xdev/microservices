package com.example.AuthService.infrastructure.persistence.entities;

import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleJpaEntity {

    @Id
    private UUID id;

    @Column(unique = true, nullable = false)
    private String name;

    /**
     * Les permissions sont stockées dans une table jointe 'role_permissions'.
     * FetchType.EAGER est approprié ici car un rôle sans ses permissions
     * est rarement utile pour les contrôles d'accès.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "role_permissions", joinColumns = @JoinColumn(name = "role_id"))
    @Column(name = "permission_name")
    private Set<String> permissions;
}