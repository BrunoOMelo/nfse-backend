package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteRemetente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CteRemetenteRepository extends JpaRepository<CteRemetente, UUID> {
    
    Optional<CteRemetente> findByIdDocFiscal(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
