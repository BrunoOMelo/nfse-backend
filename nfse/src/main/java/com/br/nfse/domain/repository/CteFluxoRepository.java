package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteFluxo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CteFluxoRepository extends JpaRepository<CteFluxo, UUID> {
    
    List<CteFluxo> findByIdDocFiscalOrderBySequencia(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
