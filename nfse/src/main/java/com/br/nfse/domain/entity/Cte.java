package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "cte")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cte {

    // Identificador raiz do CT-e
    @Id
    @Column(name = "id_cte")
    private java.util.UUID idCte;

    @Column(name = "numero_cte")
    private Long numeroCte;

    @Column(name = "serie_cte")
    private String serieCte;

    @Column(name = "data_emissao_cte")
    private OffsetDateTime dataEmissaoCte;

    @Column(name = "chave_acesso_cte", length = 100, unique = true)
    private String chaveAcessoCte;

    @Column(name = "codigo_municipio_envio", length = 7)
    private String codigoMunicipioEnvio;

    @Column(name = "tipo_servico")
    private String tipoServico;

    @Column(name = "modal")
    private String modal;

    @Column(name = "modelo_documento")
    private String modeloDocumento;

    // Campos essenciais na raiz CT-e
    @Column(name = "status_sefaz")
    private String statusSefaz;

    @Column(name = "tipo_documento")
    private String tipoDocumento;

    @Column(name = "tipo_cte")
    private String tipoCte;

    @Column(name = "natureza_operacao")
    private String naturezaOperacao;

    @Column(name = "cfop")
    private String cfop;

    @Column(name = "valor_total", precision = 18, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "valor_receber", precision = 18, scale = 2)
    private BigDecimal valorReceber;

    @Column(name = "valor_imposto", precision = 18, scale = 2)
    private BigDecimal valorImposto;

    @Column(name = "peso_bruto", precision = 18, scale = 3)
    private BigDecimal pesoBruto;

    @Column(name = "peso_liquido", precision = 18, scale = 3)
    private BigDecimal pesoLiquido;

    @Column(name = "quantidade_volumes")
    private Integer quantidadeVolumes;

    @Column(name = "especie_volumes", length = 50)
    private String especieVolumes;

    @Column(name = "marca_volumes", length = 50)
    private String marcaVolumes;

    @Column(name = "numero_volumes", length = 50)
    private String numeroVolumes;

    @Column(name = "valor_carga", precision = 18, scale = 2)
    private BigDecimal valorCarga;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "data_prevista_entrega")
    private LocalDate dataPrevistaEntrega;

    @Column(name = "data_entrega")
    private LocalDate dataEntrega;

    @Column(name = "tipo_documento_anterior", length = 2)
    private String tipoDocumentoAnterior;

    @Column(name = "numero_documento_anterior")
    private Long numeroDocumentoAnterior;

    @Column(name = "serie_documento_anterior", length = 3)
    private String serieDocumentoAnterior;

    @Column(name = "subserie_documento_anterior", length = 2)
    private String subserieDocumentoAnterior;

    @Column(name = "valor_documento_anterior", precision = 18, scale = 2)
    private BigDecimal valorDocumentoAnterior;

    @Column(name = "data_emissao_documento_anterior")
    private LocalDate dataEmissaoDocumentoAnterior;

    // Dados de Origem
    @Column(name = "codigo_municipio_origem", length = 7)
    private String codigoMunicipioOrigem;

    @Column(name = "nome_municipio_origem", length = 100)
    private String nomeMunicipioOrigem;

    @Column(name = "uf_origem")
    private String ufOrigem;

    // Dados de Destino
    @Column(name = "codigo_municipio_destino", length = 7)
    private String codigoMunicipioDestino;

    @Column(name = "nome_municipio_destino", length = 100)
    private String nomeMunicipioDestino;

    @Column(name = "uf_destino")
    private String ufDestino;

    // Dados de Coleta
    @Column(name = "codigo_municipio_coleta", length = 7)
    private String codigoMunicipioColeta;

    @Column(name = "nome_municipio_coleta", length = 100)
    private String nomeMunicipioColeta;

    @Column(name = "uf_coleta")
    private String ufColeta;

    @Column(name = "cep_coleta")
    private String cepColeta;

    @Column(name = "logradouro_coleta", length = 200)
    private String logradouroColeta;

    @Column(name = "numero_coleta")
    private String numeroColeta;

    @Column(name = "complemento_coleta", length = 100)
    private String complementoColeta;

    @Column(name = "bairro_coleta", length = 100)
    private String bairroColeta;

    // Dados de Entrega
    @Column(name = "codigo_municipio_entrega", length = 7)
    private String codigoMunicipioEntrega;

    @Column(name = "nome_municipio_entrega", length = 100)
    private String nomeMunicipioEntrega;

    @Column(name = "uf_entrega")
    private String ufEntrega;

    @Column(name = "cep_entrega")
    private String cepEntrega;

    @Column(name = "logradouro_entrega", length = 200)
    private String logradouroEntrega;

    @Column(name = "numero_entrega")
    private String numeroEntrega;

    @Column(name = "complemento_entrega", length = 100)
    private String complementoEntrega;

    @Column(name = "bairro_entrega", length = 100)
    private String bairroEntrega;

    @Column(name = "data_entrega_prevista")
    private LocalDate dataEntregaPrevista;

    @Column(name = "data_entrega_realizada")
    private LocalDate dataEntregaRealizada;

    @Column(name = "hora_entrega_prevista")
    private String horaEntregaPrevista;

    @Column(name = "hora_entrega_realizada")
    private String horaEntregaRealizada;

    // Dados de Redespacho
    @Column(name = "codigo_municipio_redespacho", length = 7)
    private String codigoMunicipioRedespacho;

    @Column(name = "nome_municipio_redespacho", length = 100)
    private String nomeMunicipioRedespacho;

    @Column(name = "uf_redespacho")
    private String ufRedespacho;

    // Relacionamento com percurso
    @OneToMany(mappedBy = "cte", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<CtePercurso> percurso;
}
