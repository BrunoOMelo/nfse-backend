package com.br.nfse.domain.entity;

public enum TipoBase {
    CENTRO_OPERACIONAL("Centro Operacional"),
    LOJA("Loja"),
    QUIOSQUE("Quiosque"),
    CONTAINER("ContÃªiner");

    private final String descricao;

    TipoBase(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}

