package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.util.UUID;

@Entity
@Table(name = "cte_documento_anexo")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteDocumentoAnexo {

    @Id
    @Column(name = "id_documento")
    private UUID idDocumento = UUID.randomUUID();

    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "sequencia")
    private Integer sequencia;

    @Column(name = "tipo_documento", length = 10)
    private String tipoDocumento;

    @Column(name = "chave_documento", length = 44)
    private String chaveDocumento;

    // Relacionamento com Cte (opcional, para facilitar consultas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal", insertable = false, updatable = false)
    private Cte cte;
}

