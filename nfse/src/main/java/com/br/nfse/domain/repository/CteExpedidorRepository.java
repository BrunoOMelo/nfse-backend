package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteExpedidor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CteExpedidorRepository extends JpaRepository<CteExpedidor, UUID> {
    
    Optional<CteExpedidor> findByIdDocFiscal(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
