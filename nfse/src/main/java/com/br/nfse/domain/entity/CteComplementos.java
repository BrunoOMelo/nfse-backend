package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.util.UUID;

@Entity
@Table(name = "cte_complementos")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteComplementos {

    @Id
    @Column(name = "id_doc_fiscal")
    private UUID idDocFiscal;

    @Column(name = "carac_adicional")
    private String caracAdicional;

    @Column(name = "carac_servico")
    private String caracServico;

    @Column(name = "origem_calculo")
    private String origemCalculo;

    @Column(name = "destino_calculo")
    private String destinoCalculo;

    @Column(name = "observacao_complementar", columnDefinition = "TEXT")
    private String observacaoComplementar;

    @Column(name = "obs_campo")
    private String obsCampo;

    @Column(name = "obs_texto", columnDefinition = "TEXT")
    private String obsTexto;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal")
    @MapsId
    private DocumentoFiscal documentoFiscal;
}

