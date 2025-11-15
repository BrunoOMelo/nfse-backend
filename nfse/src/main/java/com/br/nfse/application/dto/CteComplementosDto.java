package com.br.nfse.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteComplementosDto {
    private String caracAdicional;
    private String caracServico;
    private String origemCalculo;
    private String destinoCalculo;
    private String observacaoComplementar;
    private String obsCampo;
    private String obsTexto;
}
