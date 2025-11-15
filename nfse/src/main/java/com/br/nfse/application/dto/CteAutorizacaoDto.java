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
public class CteAutorizacaoDto {
    private UUID idAutorizacao;
    private UUID idDocFiscal;
    private Integer sequencia;
    private String cnpjAutorizado;
    private String cpfAutorizado;
}
