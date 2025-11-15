package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.util.UUID;

@Entity
@Table(name = "cte_autorizacao")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteAutorizacao {

    @Id
    @Column(name = "id_autorizacao")
    private UUID idAutorizacao = UUID.randomUUID();

    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "sequencia")
    private Integer sequencia;

    @Column(name = "cnpj_autorizado", length = 14)
    private String cnpjAutorizado;

    @Column(name = "cpf_autorizado", length = 11)
    private String cpfAutorizado;

    // Relacionamento com Cte (opcional, para facilitar consultas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal", insertable = false, updatable = false)
    private Cte cte;
}

