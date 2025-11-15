package com.br.nfse.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteEmitenteDto {
    private String cnpjEmitente;
    private String ieEmitente;
    private String nomeEmitente;
    private String fantasiaEmitente;
    private String logradouroEmitente;
    private String numeroEmitente;
    private String bairroEmitente;
    private String municipioEmitente;
    private String ufEmitente;
    private String cepEmitente;
    private String crtEmitente;
}