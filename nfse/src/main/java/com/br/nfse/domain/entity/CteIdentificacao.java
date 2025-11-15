package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.util.UUID;

@Entity
@Table(name = "cte_identificacao")
@Filter(
    name = "tenantFilter",
    condition = "exists (select 1 from documento_fiscal df where df.id_doc_fiscal = id_doc_fiscal and df.id_empreendimento = :tenantId)"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CteIdentificacao {
    @Id
    @Column(name = "id_doc_fiscal")
    private UUID idDocFiscal;
    @Column(name = "codigo_uf")
    private String codigoUf;
    @Column(name = "codigo_cte")
    private String codigoCte;
    @Column(name = "tipo_impressao")
    private String tipoImpressao;
    @Column(name = "tipo_emissao")
    private String tipoEmissao;
    @Column(name = "codigo_verificador")
    private String codigoVerificador;
    @Column(name = "ambiente_sefaz")
    private String ambienteSefaz;
    @Column(name = "processo_emissao")
    private String processoEmissao;
    @Column(name = "versao_processo")
    private String versaoProcesso;
    @Column(name = "retira")
    private String retira;
    @Column(name = "indicador_ie_tomador")
    private String indicadorIeTomador;
    @Column(name = "tomador")
    private String tomador;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal")
    @MapsId
    private DocumentoFiscal documentoFiscal;
}
