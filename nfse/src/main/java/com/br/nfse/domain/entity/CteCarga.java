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
@Table(name = "cte_carga")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteCarga {

    @Id
    @Column(name = "id_doc_fiscal")
    private UUID idDocFiscal;

    @Column(name = "valor_carga_averbada", precision = 18, scale = 2)
    private BigDecimal valorCargaAverbada;

    @Column(name = "produto_predominante")
    private String produtoPredominante;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal")
    @MapsId
    private DocumentoFiscal documentoFiscal;
}

