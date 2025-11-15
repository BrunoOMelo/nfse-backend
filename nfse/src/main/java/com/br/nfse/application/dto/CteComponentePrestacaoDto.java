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
public class CteComponentePrestacaoDto {
    private UUID idComponente;
    private UUID idDocFiscal;
    private Integer sequencia;
    private String nomeComponente;
    private BigDecimal valorComponente;
}
