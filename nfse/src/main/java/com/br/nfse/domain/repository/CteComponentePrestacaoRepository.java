package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteComponentePrestacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CteComponentePrestacaoRepository extends JpaRepository<CteComponentePrestacao, UUID> {
    
    List<CteComponentePrestacao> findByIdDocFiscalOrderBySequencia(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
