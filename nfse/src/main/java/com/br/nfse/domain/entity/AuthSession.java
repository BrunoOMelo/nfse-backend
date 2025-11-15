package com.br.nfse.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "usuario_sessao", indexes = {
    @Index(name = "idx_usuario_sessao_usuario", columnList = "usuario_id"),
    @Index(name = "idx_usuario_sessao_expira_em", columnList = "expira_em")
})
@Getter
@Setter
public class AuthSession {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "usuario_id", nullable = false)
    private UUID userId;

    @Column(name = "tenant_id")
    private UUID tenantId;

    @Column(name = "token", nullable = false, unique = true, length = 120)
    private String token;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "atualizado_em", nullable = false)
    private Instant updatedAt;

    @Column(name = "expira_em", nullable = false)
    private Instant expiresAt;

    @Column(name = "revogado_em")
    private Instant revokedAt;

    public boolean isActive(Instant reference) {
        if (reference == null) {
            throw new IllegalArgumentException("reference must not be null");
        }
        if (revokedAt != null) {
            return false;
        }
        if (expiresAt == null) {
            return false;
        }
        return !expiresAt.isBefore(reference);
    }

    public void markRevoked(Instant instant) {
        if (instant == null) {
            throw new IllegalArgumentException("instant must not be null");
        }
        revokedAt = instant;
        updatedAt = instant;
    }

    public void updateTenant(UUID newTenantId, Instant instant) {
        if (instant == null) {
            throw new IllegalArgumentException("instant must not be null");
        }
        tenantId = newTenantId;
        updatedAt = instant;
    }

    public void refreshExpiration(Instant newExpiration, Instant instant) {
        if (newExpiration == null) {
            throw new IllegalArgumentException("newExpiration must not be null");
        }
        if (instant == null) {
            throw new IllegalArgumentException("instant must not be null");
        }
        expiresAt = newExpiration;
        updatedAt = instant;
    }
}
