package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "base_configuracao",
    indexes = {
        @Index(name = "idx_base_configuracao_base_id", columnList = "base_id"),
        @Index(name = "idx_base_configuracao_chave", columnList = "chave"),
        @Index(name = "idx_base_configuracao_base_chave", columnList = "base_id, chave", unique = true)
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BaseConfiguracao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "base_id")
    private Base base;

    @Column(name = "chave", length = 100)
    private String chave = "";

    @Column(name = "valor", columnDefinition = "TEXT")
    private String valor = "";

    @Column(name = "tipo_dado", length = 20)
    private String tipoDado = "STRING"; // STRING, NUMBER, BOOLEAN, JSON

    @Column(name = "descricao", length = 255)
    private String descricao = "";

    @Column(name = "categoria", length = 50)
    private String categoria = "SISTEMA"; // INTEGRACAO, PREFERENCIA, SISTEMA, etc.

    @Column(name = "sensiveis")
    private Boolean sensiveis = false; // Para tokens, senhas, etc.

    @Column(name = "ativo")
    private Boolean ativo = true;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    @Column(name = "usuario_criacao", length = 100)
    private String usuarioCriacao = "";

    @Column(name = "usuario_atualizacao", length = 100)
    private String usuarioAtualizacao = "";

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dataAtualizacao = LocalDateTime.now();
    }
}
