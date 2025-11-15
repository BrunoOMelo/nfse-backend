package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "cte_percurso")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CtePercurso {

    @Id
    @Column(name = "id_percurso")
    private UUID idPercurso = UUID.randomUUID();

    @Column(name = "id_cte")
    private UUID idCte;

    @Column(name = "sequencia")
    private Integer sequencia;

    @Column(name = "codigo_municipio", length = 7)
    private String codigoMunicipio;

    @Column(name = "nome_municipio", length = 100)
    private String nomeMunicipio;

    @Column(name = "uf", length = 2)
    private String uf;

    @Column(name = "tipo_operacao", length = 20)
    private String tipoOperacao; // REDESPACHO, TRANSBORDO, FISCALIZACAO, etc.

    @Column(name = "observacoes", length = 500)
    private String observacoes;

    // Relacionamento com CT-e (opcional, para facilitar consultas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cte", insertable = false, updatable = false)
    private Cte cte;
}
