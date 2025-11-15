package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.util.UUID;

@Entity
@Table(name = "cte_emitente")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteEmitente {

    @Id
    @Column(name = "id_doc_fiscal")
    private UUID idDocFiscal;

    @Column(name = "cnpj_emitente")
    private String cnpjEmitente;

    @Column(name = "ie_emitente")
    private String ieEmitente;

    @Column(name = "nome_emitente")
    private String nomeEmitente;

    @Column(name = "fantasia_emitente")
    private String fantasiaEmitente;

    @Column(name = "logradouro_emitente")
    private String logradouroEmitente;

    @Column(name = "numero_emitente")
    private String numeroEmitente;

    @Column(name = "bairro_emitente")
    private String bairroEmitente;

    @Column(name = "municipio_emitente")
    private String municipioEmitente;

    @Column(name = "uf_emitente")
    private String ufEmitente;

    @Column(name = "cep_emitente")
    private String cepEmitente;

    @Column(name = "crt_emitente")
    private String crtEmitente;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal")
    @MapsId
    private DocumentoFiscal documentoFiscal;
}

