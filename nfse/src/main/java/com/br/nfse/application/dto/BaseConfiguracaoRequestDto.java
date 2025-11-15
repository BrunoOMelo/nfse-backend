package com.br.nfse.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BaseConfiguracaoRequestDto {

    private UUID baseId;
    private String chave;
    private String valor;
    private String tipoDado;
    private String descricao;
    private String categoria;
    private Boolean sensiveis;
    private Boolean ativo;
}