package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteDestinatario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CteDestinatarioRepository extends JpaRepository<CteDestinatario, UUID> {
    
    Optional<CteDestinatario> findByIdDocFiscal(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
