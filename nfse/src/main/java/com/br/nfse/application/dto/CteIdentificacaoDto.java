package com.br.nfse.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteIdentificacaoDto {
    private String codigoUf;
    private String codigoCte;
    private String tipoImpressao;
    private String tipoEmissao;
    private String codigoVerificador;
    private String ambienteSefaz;
    private String processoEmissao;
    private String versaoProcesso;
    private String retira;
    private String indicadorIeTomador;
    private String tomador;
}