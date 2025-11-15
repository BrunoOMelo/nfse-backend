package com.br.nfse.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "xml_entrada")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class XmlEntrada {

    @Id
    @Column(name = "id_xml", nullable = false)
    private UUID idXml;

    // VÃ­nculo novo direto com CTE
    @Column(name = "id_cte")
    private UUID idCte;

    @Column(name = "tipo_documento", nullable = false, length = 20)
    private String tipoDocumento;

    @Column(name = "nome_arquivo", length = 255)
    private String nomeArquivo;

    @Column(name = "tamanho_bytes")
    private Long tamanhoBytes;

    @Column(name = "conteudo_xml", nullable = false, columnDefinition = "TEXT")
    private String conteudoXml;

    @Column(name = "hash_arquivo", length = 64)
    private String hashArquivo;

    @Column(name = "data_upload", nullable = false)
    private OffsetDateTime dataUpload;

    @Column(name = "status_processamento", nullable = false, length = 20)
    private String statusProcessamento;

    @Column(name = "erro_processamento", columnDefinition = "TEXT")
    private String erroProcessamento;

    // Relacionamento com Cte (quando id_cte for populado)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cte", insertable = false, updatable = false)
    private Cte cte;

    // Enums para status
    public enum StatusProcessamento {
        PROCESSANDO, SUCESSO, ERRO, PENDENTE
    }
}
