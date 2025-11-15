package com.br.nfse.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteCargaQuantidadeDto {
    private UUID idQuantidade;
    private UUID idDocFiscal;
    private Integer sequencia;
    private String codigoUnidade;
    private String tipoMedida;
    private BigDecimal quantidadeCarga;
}
