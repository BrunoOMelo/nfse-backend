package com.br.nfse.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;

@Entity
@Table(name = "documento_fiscal_item")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
public class DocumentoFiscalItem {

    @Id
    @Column(name = "id_item", nullable = false)
    private Long idItem;

    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "descricao", nullable = false, length = 500)
    private String descricao;

    @Column(name = "quantidade", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantidade;

    @Column(name = "valor_unitario", nullable = false, precision = 18, scale = 2)
    private BigDecimal valorUnitario;

    @Column(name = "valor_total", nullable = false, precision = 18, scale = 2)
    private BigDecimal valorTotal;
}

