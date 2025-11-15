package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.CtePercurso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CtePercursoRepository extends JpaRepository<CtePercurso, UUID> {
    List<CtePercurso> findByIdCteOrderBySequencia(UUID idCte);

    @Query("SELECT p FROM CtePercurso p WHERE p.idCte = :idCte ORDER BY p.sequencia")
    List<CtePercurso> findByCteIdOrderBySequencia(@Param("idCte") UUID idCte);
}
