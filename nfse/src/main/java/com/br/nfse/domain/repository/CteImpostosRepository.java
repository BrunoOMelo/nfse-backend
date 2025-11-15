package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteImpostos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CteImpostosRepository extends JpaRepository<CteImpostos, UUID> {
}
