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
public class CteFluxoDto {
    private UUID idFluxo;
    private UUID idDocFiscal;
    private Integer sequencia;
    private String aeroportoOrigem;
    private String aeroportoDestino;
    private String observacoes;
}
