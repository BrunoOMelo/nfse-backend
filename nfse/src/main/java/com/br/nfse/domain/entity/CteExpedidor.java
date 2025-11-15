package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.util.UUID;

@Entity
@Table(name = "cte_expedidor")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteExpedidor {

    @Id
    @Column(name = "id_expedidor")
    private UUID idExpedidor = UUID.randomUUID();

    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "cnpj", length = 14)
    private String cnpj;

    @Column(name = "ie", length = 20)
    private String ie;

    @Column(name = "nome_razao_social", length = 200)
    private String nomeRazaoSocial;

    // Endereço do expedidor
    @Column(name = "logradouro", length = 200)
    private String logradouro;

    @Column(name = "numero", length = 10)
    private String numero;

    @Column(name = "bairro", length = 100)
    private String bairro;

    @Column(name = "codigo_municipio", length = 7)
    private String codigoMunicipio;

    @Column(name = "nome_municipio", length = 100)
    private String nomeMunicipio;

    @Column(name = "cep", length = 8)
    private String cep;

    @Column(name = "uf", length = 2)
    private String uf;

    @Column(name = "pais", length = 50)
    private String pais;

    // Relacionamento com Cte (opcional, para facilitar consultas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal", insertable = false, updatable = false)
    private Cte cte;
}

