package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteModalAereo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CteModalAereoRepository extends JpaRepository<CteModalAereo, UUID> {
}
