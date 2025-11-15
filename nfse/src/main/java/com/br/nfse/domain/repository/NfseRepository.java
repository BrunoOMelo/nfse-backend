package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.Nfse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface NfseRepository extends JpaRepository<Nfse, UUID> {
}



