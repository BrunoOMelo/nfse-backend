package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.UserCredentialAudit;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCredentialAuditRepository extends JpaRepository<UserCredentialAudit, UUID> {
}

