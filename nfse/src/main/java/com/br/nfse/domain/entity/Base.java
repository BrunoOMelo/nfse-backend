package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "empreendimento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Base {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_empreendimento")
    private UUID id;

    @Column(name = "identificacao", length = 100)
    private String identificacao = "";

    @Column(name = "cnpj", unique = true, length = 14)
    private String cnpj;

    @Column(name = "razao_social", length = 200)
    private String razaoSocial = "";

    @Column(name = "nome_fantasia", length = 200)
    private String nomeFantasia = "";

    @Column(name = "inscricao_estadual", length = 20)
    private String inscricaoEstadual = "";

    @Column(name = "inscricao_municipal", length = 20)
    private String inscricaoMunicipal = "";

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_base")
    private TipoBase tipoBase = TipoBase.CENTRO_OPERACIONAL;

    @Column(name = "ativo")
    private Boolean ativo = true;

    // Dados do ResponsÃ¡vel
    @Column(name = "responsavel_nome", length = 100)
    private String responsavelNome = "";

    @Column(name = "responsavel_sobrenome", length = 100)
    private String responsavelSobrenome = "";

    @Column(name = "responsavel_cpf", length = 11)
    private String responsavelCpf = "";

    @Column(name = "responsavel_telefone", length = 20)
    private String responsavelTelefone = "";

    @Column(name = "responsavel_email", length = 100)
    private String responsavelEmail = "";

    // EndereÃ§o
    @Column(name = "logradouro", length = 200)
    private String logradouro = "";

    @Column(name = "numero", length = 20)
    private String numero = "";

    @Column(name = "complemento", length = 100)
    private String complemento = "";

    @Column(name = "bairro", length = 100)
    private String bairro = "";

    @Column(name = "municipio", length = 100)
    private String municipio = "";

    @Column(name = "uf", length = 2)
    private String uf = "";

    @Column(name = "cep", length = 8)
    private String cep = "";

    @Column(name = "pais", length = 50)
    private String pais = "Brasil";

    // Dados Operacionais
    @Column(name = "capacidade_armazenamento", precision = 10, scale = 2)
    private java.math.BigDecimal capacidadeArmazenamento;

    @Column(name = "area_total", precision = 10, scale = 2)
    private java.math.BigDecimal areaTotal;

    @Column(name = "licenca_ambiental", length = 50)
    private String licencaAmbiental;

    // Dados de Contato
    @Column(name = "telefone_principal", length = 20)
    private String telefonePrincipal;

    @Column(name = "telefone_secundario", length = 20)
    private String telefoneSecundario;

    @Column(name = "email_principal", length = 100)
    private String emailPrincipal;

    @Column(name = "email_secundario", length = 100)
    private String emailSecundario;

    // Dados de Auditoria
    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    @Column(name = "usuario_criacao", length = 100)
    private String usuarioCriacao = "";

    @Column(name = "usuario_atualizacao", length = 100)
    private String usuarioAtualizacao = "";

    @Column(name = "configuracoes_fiscais", columnDefinition = "JSONB")
    private String configuracoesFiscais;

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dataAtualizacao = LocalDateTime.now();
    }
}
