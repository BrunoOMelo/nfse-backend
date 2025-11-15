package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CtePrestacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CtePrestacaoRepository extends JpaRepository<CtePrestacao, UUID> {
    
    Optional<CtePrestacao> findByIdDocFiscal(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
