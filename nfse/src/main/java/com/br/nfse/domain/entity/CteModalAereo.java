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
@Table(name = "cte_modal_aereo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteModalAereo {

    @Id
    @Column(name = "id_doc_fiscal")
    private UUID idDocFiscal;

    @Column(name = "numero_oca")
    private String numeroOca;

    @Column(name = "classe_tarifa")
    private String classeTarifa;

    @Column(name = "valor_tarifa", precision = 18, scale = 2)
    private BigDecimal valorTarifa;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal")
    @MapsId
    private DocumentoFiscal documentoFiscal;
}

