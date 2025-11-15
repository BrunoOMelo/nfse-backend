package com.br.nfse.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteProtocoloDto {
    private String numeroProtocolo;
    private OffsetDateTime dataAutorizacao;
    private String statusSefazCodigo;
    private String statusSefazMotivo;
}
