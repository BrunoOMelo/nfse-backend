package com.br.nfse.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteDto {
    private UUID idCte;
    private Long numeroCte;
    private String serieCte;
    private OffsetDateTime dataEmissaoCte;
    private String chaveAcessoCte;
    private String codigoMunicipioEnvio;
    private String tipoServico;
    private String modal;
    private String modeloDocumento;
    private String tipoCte;
    private String naturezaOperacao;
    private String cfop;
    private BigDecimal valorTotal;
    private BigDecimal valorReceber;
    private BigDecimal valorImposto;
    private BigDecimal pesoBruto;
    private BigDecimal pesoLiquido;
    private Integer quantidadeVolumes;
    private String especieVolumes;
    private String marcaVolumes;
    private String numeroVolumes;
    private BigDecimal valorCarga;
    private String observacoes;
    private LocalDate dataPrevistaEntrega;
    private LocalDate dataEntrega;
    private String tipoDocumentoAnterior;
    private Long numeroDocumentoAnterior;
    private String serieDocumentoAnterior;
    private String subserieDocumentoAnterior;
    private BigDecimal valorDocumentoAnterior;
    private LocalDate dataEmissaoDocumentoAnterior;

    // Dados de Origem
    private String codigoMunicipioOrigem;
    private String nomeMunicipioOrigem;
    private String ufOrigem;

    // Dados de Destino
    private String codigoMunicipioDestino;
    private String nomeMunicipioDestino;
    private String ufDestino;

    // Dados de Coleta
    private String codigoMunicipioColeta;
    private String nomeMunicipioColeta;
    private String ufColeta;
    private String cepColeta;
    private String logradouroColeta;
    private String numeroColeta;
    private String complementoColeta;
    private String bairroColeta;

    // Dados de Entrega
    private String codigoMunicipioEntrega;
    private String nomeMunicipioEntrega;
    private String ufEntrega;
    private String cepEntrega;
    private String logradouroEntrega;
    private String numeroEntrega;
    private String complementoEntrega;
    private String bairroEntrega;
    private LocalDate dataEntregaPrevista;
    private LocalDate dataEntregaRealizada;
    private String horaEntregaPrevista;
    private String horaEntregaRealizada;

    // Dados de Redespacho
    private String codigoMunicipioRedespacho;
    private String nomeMunicipioRedespacho;
    private String ufRedespacho;

    // Percurso como lista de objetos
    private List<CtePercursoDto> percurso;
    
    // Grupos detalhados foram removidos do payload padrÃ£o; serÃ£o obtidos on-demand
}