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
@Table(name = "cte_carga_quantidade")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteCargaQuantidade {

    @Id
    @Column(name = "id_quantidade")
    private UUID idQuantidade = UUID.randomUUID();

    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "sequencia")
    private Integer sequencia;

    @Column(name = "codigo_unidade", length = 2)
    private String codigoUnidade;

    @Column(name = "tipo_medida", length = 50)
    private String tipoMedida;

    @Column(name = "quantidade_carga", precision = 18, scale = 4)
    private BigDecimal quantidadeCarga;

    // Relacionamento com Cte (opcional, para facilitar consultas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal", insertable = false, updatable = false)
    private Cte cte;
}

