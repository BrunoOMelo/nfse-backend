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
public class CtePrestacaoDto {
    private UUID idPrestacao;
    private UUID idDocFiscal;
    private BigDecimal valorTotalPrestacao;
    private BigDecimal valorReceber;
}
