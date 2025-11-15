package com.br.nfse.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class NfseDto {
    private UUID idDocFiscal;
    private Long rpsNumero;
    private String rpsSerie;
    private OffsetDateTime rpsDataEmissao;
    private LocalDate dataCompetencia;
    private String codigoVerificacao;
    private Short naturezaOperacao;
    private String itemListaServico;
    private String codigoCnae;
    private String codigoTributacaoMunicipio;
    private String discriminacao;
    private String codigoMunicipioPrestacao;
    private Boolean optanteSimplesNacional;
    private Boolean incentivadorCultural;
    private BigDecimal valorServicos;
    private BigDecimal valorDeducoes;
    private BigDecimal baseCalculo;
    private BigDecimal aliquotaIss;
    private BigDecimal valorIss;
    private BigDecimal valorLiquidoNfse;
    private BigDecimal valorIssRetido;
    private BigDecimal valorPis;
    private BigDecimal valorCofins;
    private BigDecimal valorInss;
    private BigDecimal valorIr;
    private BigDecimal valorCsll;

    // Detailed tax objects for frontend usage
    private TaxDto iss;
    private TaxDto issRetido;
    private TaxDto pis;
    private TaxDto cofins;
    private TaxDto inss;
    private TaxDto ir;
    private TaxDto csll;
    private String intermediarioCnpjCpf;
    private String intermediarioRazaoSocial;
    private String codigoObra;
    private String art;
}
