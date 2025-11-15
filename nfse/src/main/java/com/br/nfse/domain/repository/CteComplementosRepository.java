package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteComplementos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CteComplementosRepository extends JpaRepository<CteComplementos, UUID> {
}
