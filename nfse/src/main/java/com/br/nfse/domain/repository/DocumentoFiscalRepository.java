package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.DocumentoFiscal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface DocumentoFiscalRepository extends JpaRepository<DocumentoFiscal, UUID> {
}



