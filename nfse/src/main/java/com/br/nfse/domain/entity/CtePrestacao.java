package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;
import org.hibernate.annotations.Filter;

@Entity
@Filter(name = "tenantFilter", condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)")
@Table(name = "cte_prestacao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CtePrestacao {

    @Id
    @Column(name = "id_prestacao")
    private UUID idPrestacao = UUID.randomUUID();

    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "valor_total_prestacao", precision = 18, scale = 2)
    private BigDecimal valorTotalPrestacao;

    @Column(name = "valor_receber", precision = 18, scale = 2)
    private BigDecimal valorReceber;

    // Relacionamento com Cte (opcional, para facilitar consultas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal", insertable = false, updatable = false)
    private Cte cte;
}

