package com.br.nfse.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "usuario_credencial_auditoria",
    indexes = {
        @Index(name = "idx_usuario_auditoria_usuario", columnList = "usuario_id"),
        @Index(name = "idx_usuario_auditoria_acao", columnList = "acao")
    }
)
@Getter
@Setter
public class UserCredentialAudit {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "usuario_id", nullable = false)
    private UUID userId;

    @Column(name = "ator_id")
    private UUID actorId;

    @Column(name = "acao", nullable = false, length = 80)
    private String action;

    @Column(name = "detalhes", columnDefinition = "JSONB")
    private String details;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onPersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}

