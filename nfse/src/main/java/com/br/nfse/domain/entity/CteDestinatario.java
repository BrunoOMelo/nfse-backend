package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;
import org.hibernate.annotations.Filter;

@Entity
@Filter(name = "tenantFilter", condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)")
@Table(name = "cte_destinatario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteDestinatario {

    @Id
    @Column(name = "id_destinatario")
    private UUID idDestinatario = UUID.randomUUID();

    @Column(name = "id_doc_fiscal", nullable = false)
    private UUID idDocFiscal;

    @Column(name = "cnpj", length = 14)
    private String cnpj;

    @Column(name = "ie", length = 20)
    private String ie;

    @Column(name = "nome_razao_social", length = 200)
    private String nomeRazaoSocial;

    @Column(name = "telefone", length = 20)
    private String telefone;

    @Column(name = "email", length = 100)
    private String email;

    // Endereço do destinatário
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

    // Relacionamento com Cte (opcional, para facilitar consultas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal", insertable = false, updatable = false)
    private Cte cte;
}

