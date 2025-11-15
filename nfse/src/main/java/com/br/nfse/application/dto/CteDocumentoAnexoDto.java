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
public class CteDocumentoAnexoDto {
    private UUID idDocumento;
    private UUID idDocFiscal;
    private Integer sequencia;
    private String tipoDocumento;
    private String chaveDocumento;
}
