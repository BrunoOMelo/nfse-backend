package com.br.nfse.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class DocumentoFiscalDto {
    private UUID idDocFiscal;
    private UUID idOperacaoTransporte;
    private UUID idEmpreendimento;
    private String tipoDocumento; // enum string
    private Long numeroDocumento;
    private String serie;
    private String chaveAcesso;
    private String statusSefaz; // enum string
    private OffsetDateTime dataEmissao;
    private BigDecimal valorTotal;
}

