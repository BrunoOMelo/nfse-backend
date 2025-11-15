package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.UserBase;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserBaseRepository extends JpaRepository<UserBase, UUID> {

    @Query("""
        select ub
        from UserBase ub
        where ub.user.id = :userId
          and ub.endAt is null
          and ub.base.ativo = true
        """)
    List<UserBase> findActiveAssignments(@Param("userId") UUID userId);

    @Query("""
        select ub
        from UserBase ub
        where ub.base.id = :baseId
          and ub.endAt is null
        """)
    List<UserBase> findActiveAssignmentsByBase(@Param("baseId") UUID baseId);

    @Query("""
        select ub.base.id
        from UserBase ub
        where ub.user.id = :userId
          and ub.endAt is null
          and ub.base.ativo = true
        """)
    List<UUID> findActiveBaseIds(@Param("userId") UUID userId);

    Optional<UserBase> findByUserIdAndBaseIdAndEndAtIsNull(UUID userId, UUID baseId);

    boolean existsByUserIdAndBaseIdAndEndAtIsNull(UUID userId, UUID baseId);

    long countByBaseIdAndEndAtIsNull(UUID baseId);

    long countByEndAtIsNull();
}
