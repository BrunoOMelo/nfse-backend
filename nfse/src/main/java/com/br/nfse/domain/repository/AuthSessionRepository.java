package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.AuthSession;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthSessionRepository extends JpaRepository<AuthSession, UUID> {

    Optional<AuthSession> findByToken(String token);

    List<AuthSession> findByUserIdAndRevokedAtIsNull(UUID userId);
}
