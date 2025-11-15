package com.br.nfse.domain.entity;

import com.br.nfse.domain.entity.converter.UserStatusConverter;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "usuario_credencial")
@Getter
@Setter
public class AuthUser {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "nome_usuario", nullable = false, unique = true, length = 120)
    private String username;

    @Column(name = "senha_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "perfil", nullable = false, length = 255)
    private String roles;

    @Column(name = "nome_completo", nullable = false, length = 180)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 180)
    private String email;

    @Column(name = "telefone", length = 40)
    private String phone;

    @Column(name = "status", nullable = false, length = 20)
    @Convert(converter = UserStatusConverter.class)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "ultimo_login_em")
    private Instant lastLoginAt;

    @Column(name = "senha_atualizada_em")
    private Instant passwordUpdatedAt;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(
        mappedBy = "user",
        fetch = FetchType.LAZY,
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<UserBase> baseLinks = new ArrayList<>();

    @PrePersist
    void onPersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (status == null) {
            status = UserStatus.ACTIVE;
        }
        if (passwordUpdatedAt == null) {
            passwordUpdatedAt = createdAt;
        }
    }

    public List<String> resolveRoles() {
        if (roles == null || roles.isBlank()) {
            return List.of();
        }
        return Arrays.stream(roles.split(","))
            .map(String::trim)
            .filter(value -> !value.isEmpty())
            .toList();
    }

    public List<UserBase> getActiveBaseLinks() {
        if (baseLinks == null || baseLinks.isEmpty()) {
            return List.of();
        }
        return Collections.unmodifiableList(baseLinks.stream()
            .filter(UserBase::isActive)
            .toList());
    }
}

