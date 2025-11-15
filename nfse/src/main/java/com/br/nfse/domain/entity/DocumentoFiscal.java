package com.br.nfse.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

@Entity
@Table(name = "documento_fiscal")
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = UUID.class))
@Filter(name = "tenantFilter", condition = "id_empreendimento = :tenantId")
@Getter
@Setter
public class DocumentoFiscal {

    @Id
    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "id_operacao_transporte")
    private UUID idOperacaoTransporte;

    @Column(name = "id_empreendimento")
    private UUID idEmpreendimento;

    @Column(name = "tipo_documento", length = 20)
    private String tipoDocumento;

    @Column(name = "numero_documento")
    private Long numeroDocumento;

    @Column(name = "serie")
    private String serie;

    @Column(name = "chave_acesso")
    private String chaveAcesso;

    @Column(name = "status_sefaz", length = 50)
    private String statusSefaz;

    @Column(name = "data_emissao")
    private OffsetDateTime dataEmissao;

    @Column(name = "valor_total", precision = 18, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "xml_emitido", columnDefinition = "TEXT")
    private String xmlEmitido;
}


