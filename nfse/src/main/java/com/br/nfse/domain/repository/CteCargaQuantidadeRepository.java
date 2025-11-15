package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteCargaQuantidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CteCargaQuantidadeRepository extends JpaRepository<CteCargaQuantidade, UUID> {
    
    List<CteCargaQuantidade> findByIdDocFiscalOrderBySequencia(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
