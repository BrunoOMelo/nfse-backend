package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteAutorizacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CteAutorizacaoRepository extends JpaRepository<CteAutorizacao, UUID> {
    
    List<CteAutorizacao> findByIdDocFiscalOrderBySequencia(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
