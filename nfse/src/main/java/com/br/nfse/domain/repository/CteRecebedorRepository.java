package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteRecebedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CteRecebedorRepository extends JpaRepository<CteRecebedor, UUID> {
    
    Optional<CteRecebedor> findByIdDocFiscal(UUID idDocFiscal);
    
    void deleteByIdDocFiscal(UUID idDocFiscal);
}
