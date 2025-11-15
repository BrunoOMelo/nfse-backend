package com.br.nfse.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class NfseIngestResponse {
    private UUID idDocFiscal;
    private DocumentoFiscalDto documentoFiscal;
    private NfseDto nfse;
}


