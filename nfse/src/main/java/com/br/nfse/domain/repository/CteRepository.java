package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.Cte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CteRepository extends JpaRepository<Cte, UUID> {
    
    /**
     * Verifica se existe um CT-e com a chave de acesso especificada
     */
    boolean existsByChaveAcessoCte(String chaveAcessoCte);
    
    /**
     * Busca um CT-e pela chave de acesso
     */
    Optional<Cte> findByChaveAcessoCte(String chaveAcessoCte);

    long countByStatusSefaz(String statusSefaz);
}
