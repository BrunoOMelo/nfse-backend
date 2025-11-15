package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteIcms;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CteIcmsRepository extends JpaRepository<CteIcms, UUID> {
    
    Optional<CteIcms> findByIdDocFiscal(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
