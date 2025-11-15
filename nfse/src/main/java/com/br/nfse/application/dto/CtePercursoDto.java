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
public class CtePercursoDto {
    private UUID idPercurso;
    private UUID idCte;
    private Integer sequencia;
    private String codigoMunicipio;
    private String nomeMunicipio;
    private String uf;
    private String tipoOperacao;
    private String observacoes;
}
