package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.AuthUser;
import com.br.nfse.domain.entity.UserStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface AuthUserRepository extends JpaRepository<AuthUser, UUID>, JpaSpecificationExecutor<AuthUser> {

    @EntityGraph(attributePaths = {"baseLinks", "baseLinks.base"})
    Optional<AuthUser> findByUsername(String username);

    @EntityGraph(attributePaths = {"baseLinks", "baseLinks.base"})
    Optional<AuthUser> findById(UUID id);

    boolean existsByEmail(String email);

    Optional<AuthUser> findByEmail(String email);

    boolean existsByUsernameIgnoreCase(String username);

    Optional<AuthUser> findByUsernameIgnoreCase(String username);

    @Query("SELECT DISTINCT u.roles FROM AuthUser u WHERE u.roles IS NOT NULL AND u.roles <> ''")
    List<String> findDistinctRoleValues();

    long countByStatus(UserStatus status);
}
