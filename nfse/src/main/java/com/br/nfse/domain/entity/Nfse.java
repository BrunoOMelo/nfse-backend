package com.br.nfse.domain.entity;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Embedded;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import com.br.nfse.domain.vo.Tax;
import org.hibernate.annotations.Filter;

@Entity
@Table(name = "nfse")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
public class Nfse {

    @Id
    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "rps_numero")
    private Long rpsNumero;

    @Column(name = "rps_serie")
    private String rpsSerie;

    @Column(name = "rps_data_emissao")
    private OffsetDateTime rpsDataEmissao;

    @Column(name = "data_competencia")
    private LocalDate dataCompetencia;

    @Column(name = "codigo_verificacao")
    private String codigoVerificacao;

    @Column(name = "natureza_operacao")
    private Short naturezaOperacao;

    @Column(name = "item_lista_servico")
    private String itemListaServico;

    @Column(name = "codigo_cnae")
    private String codigoCnae;

    @Column(name = "codigo_tributacao_municipio")
    private String codigoTributacaoMunicipio;

    @Column(name = "discriminacao")
    private String discriminacao;

    @Column(name = "codigo_municipio_prestacao")
    private String codigoMunicipioPrestacao;

    @Column(name = "optante_simples_nacional")
    private Boolean optanteSimplesNacional;

    @Column(name = "incentivador_cultural")
    private Boolean incentivadorCultural;

    @Column(name = "valor_servicos", precision = 18, scale = 2)
    private BigDecimal valorServicos;

    @Column(name = "valor_deducoes", precision = 18, scale = 2)
    private BigDecimal valorDeducoes;

    @Column(name = "base_calculo", precision = 18, scale = 2)
    private BigDecimal baseCalculo;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "type", column = @Column(name = "tipo_iss")),
        @AttributeOverride(name = "baseAmount", column = @Column(name = "base_calculo_iss", precision = 18, scale = 2)),
        @AttributeOverride(name = "rate", column = @Column(name = "aliquota_iss", precision = 10, scale = 4)),
        @AttributeOverride(name = "amount", column = @Column(name = "valor_iss", precision = 18, scale = 2))
    })
    private Tax iss;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "type", column = @Column(name = "tipo_iss_retido")),
        @AttributeOverride(name = "baseAmount", column = @Column(name = "base_calculo_iss_retido", precision = 18, scale = 2)),
        @AttributeOverride(name = "rate", column = @Column(name = "aliquota_iss_retido", precision = 10, scale = 4)),
        @AttributeOverride(name = "amount", column = @Column(name = "valor_iss_retido", precision = 18, scale = 2))
    })
    private Tax issRetido;

    @Column(name = "valor_liquido_nfse", precision = 18, scale = 2)
    private BigDecimal valorLiquidoNfse;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "type", column = @Column(name = "tipo_pis")),
        @AttributeOverride(name = "baseAmount", column = @Column(name = "base_calculo_pis", precision = 18, scale = 2)),
        @AttributeOverride(name = "rate", column = @Column(name = "aliquota_pis", precision = 10, scale = 4)),
        @AttributeOverride(name = "amount", column = @Column(name = "valor_pis", precision = 18, scale = 2))
    })
    private Tax pis;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "type", column = @Column(name = "tipo_cofins")),
        @AttributeOverride(name = "baseAmount", column = @Column(name = "base_calculo_cofins", precision = 18, scale = 2)),
        @AttributeOverride(name = "rate", column = @Column(name = "aliquota_cofins", precision = 10, scale = 4)),
        @AttributeOverride(name = "amount", column = @Column(name = "valor_cofins", precision = 18, scale = 2))
    })
    private Tax cofins;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "type", column = @Column(name = "tipo_inss")),
        @AttributeOverride(name = "baseAmount", column = @Column(name = "base_calculo_inss", precision = 18, scale = 2)),
        @AttributeOverride(name = "rate", column = @Column(name = "aliquota_inss", precision = 10, scale = 4)),
        @AttributeOverride(name = "amount", column = @Column(name = "valor_inss", precision = 18, scale = 2))
    })
    private Tax inss;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "type", column = @Column(name = "tipo_ir")),
        @AttributeOverride(name = "baseAmount", column = @Column(name = "base_calculo_ir", precision = 18, scale = 2)),
        @AttributeOverride(name = "rate", column = @Column(name = "aliquota_ir", precision = 10, scale = 4)),
        @AttributeOverride(name = "amount", column = @Column(name = "valor_ir", precision = 18, scale = 2))
    })
    private Tax ir;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "type", column = @Column(name = "tipo_csll")),
        @AttributeOverride(name = "baseAmount", column = @Column(name = "base_calculo_csll", precision = 18, scale = 2)),
        @AttributeOverride(name = "rate", column = @Column(name = "aliquota_csll", precision = 10, scale = 4)),
        @AttributeOverride(name = "amount", column = @Column(name = "valor_csll", precision = 18, scale = 2))
    })
    private Tax csll;

    @Column(name = "intermediario_cnpj_cpf")
    private String intermediarioCnpjCpf;

    @Column(name = "intermediario_razao_social")
    private String intermediarioRazaoSocial;

    @Column(name = "codigo_obra")
    private String codigoObra;

    @Column(name = "art")
    private String art;

}


