package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.hibernate.annotations.Filter;

@Entity
@Filter(name = "tenantFilter", condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)")
@Table(name = "cte_protocolo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteProtocolo {

    @Id
    @Column(name = "id_doc_fiscal")
    private UUID idDocFiscal;

    @Column(name = "numero_protocolo")
    private String numeroProtocolo;

    @Column(name = "data_autorizacao")
    private OffsetDateTime dataAutorizacao;

    @Column(name = "status_sefaz_codigo")
    private String statusSefazCodigo;

    @Column(name = "status_sefaz_motivo")
    private String statusSefazMotivo;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal")
    @MapsId
    private DocumentoFiscal documentoFiscal;
}

