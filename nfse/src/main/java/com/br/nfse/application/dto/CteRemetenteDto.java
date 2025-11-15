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
public class CteRemetenteDto {
    private UUID idRemetente;
    private UUID idDocFiscal;
    private String cnpj;
    private String ie;
    private String nomeRazaoSocial;
    private String nomeFantasia;
    private String logradouro;
    private String numero;
    private String bairro;
    private String codigoMunicipio;
    private String nomeMunicipio;
    private String cep;
    private String uf;
    private String pais;
}
