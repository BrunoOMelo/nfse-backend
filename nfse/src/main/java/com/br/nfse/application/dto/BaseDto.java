package com.br.nfse.application.dto;

import com.br.nfse.domain.entity.TipoBase;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BaseDto {

    private UUID id;
    private String identificacao;
    private String cnpj;
    private String razaoSocial;
    private String nomeFantasia;
    private String inscricaoEstadual;
    private String inscricaoMunicipal;
    private TipoBase tipoBase;
    private Boolean ativo;

    // Responsible data
    private String responsavelNome;
    private String responsavelSobrenome;
    private String responsavelCpf;
    private String responsavelTelefone;
    private String responsavelEmail;

    // Address
    private String logradouro;
    private String numero;
    private String complemento;
    private String bairro;
    private String municipio;
    private String uf;
    private String cep;
    private String pais;

    // Operational data
    private BigDecimal capacidadeArmazenamento;
    private BigDecimal areaTotal;
    private String licencaAmbiental;

    // Contact data
    private String telefonePrincipal;
    private String telefoneSecundario;
    private String emailPrincipal;
    private String emailSecundario;

    // Audit data
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private String usuarioCriacao;
    private String usuarioAtualizacao;
}