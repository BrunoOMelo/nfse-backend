package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CteProtocolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CteProtocoloRepository extends JpaRepository<CteProtocolo, UUID> {
}
