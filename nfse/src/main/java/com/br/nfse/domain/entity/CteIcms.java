package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "cte_icms")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteIcms {

    @Id
    @Column(name = "id_icms")
    private UUID idIcms = UUID.randomUUID();

    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "cst", length = 2)
    private String cst;

    @Column(name = "valor_base_calculo", precision = 18, scale = 2)
    private BigDecimal valorBaseCalculo;

    @Column(name = "aliquota_icms", precision = 5, scale = 2)
    private BigDecimal aliquotaIcms;

    @Column(name = "valor_icms", precision = 18, scale = 2)
    private BigDecimal valorIcms;

    @Column(name = "valor_total_tributos", precision = 18, scale = 2)
    private BigDecimal valorTotalTributos;

    // Relacionamento com Cte (opcional, para facilitar consultas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal", insertable = false, updatable = false)
    private Cte cte;
}

