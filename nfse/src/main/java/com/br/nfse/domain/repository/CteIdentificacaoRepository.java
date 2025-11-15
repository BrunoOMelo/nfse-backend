package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteIdentificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CteIdentificacaoRepository extends JpaRepository<CteIdentificacao, UUID> {
}
