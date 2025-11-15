package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteDocumentoAnexo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CteDocumentoAnexoRepository extends JpaRepository<CteDocumentoAnexo, UUID> {
    
    List<CteDocumentoAnexo> findByIdDocFiscalOrderBySequencia(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
