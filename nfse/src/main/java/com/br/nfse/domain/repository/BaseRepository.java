package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.entity.TipoBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BaseRepository extends JpaRepository<Base, UUID>, JpaSpecificationExecutor<Base> {

    Optional<Base> findByCnpj(String cnpj);

    List<Base> findByAtivoTrue();

    List<Base> findByTipoBase(TipoBase tipoBase);

    List<Base> findByUf(String uf);

    List<Base> findByMunicipio(String municipio);

    @Query("SELECT b FROM Base b WHERE b.ativo = true AND b.uf = :uf AND b.municipio = :municipio")
    List<Base> findByUfAndMunicipio(@Param("uf") String uf, @Param("municipio") String municipio);

    @Query("SELECT b FROM Base b WHERE b.ativo = true AND b.identificacao ILIKE %:identificacao%")
    List<Base> findByIdentificacaoContainingIgnoreCase(@Param("identificacao") String identificacao);

    @Query("SELECT b FROM Base b WHERE b.ativo = true AND (b.razaoSocial ILIKE %:termo% OR b.nomeFantasia ILIKE %:termo% OR b.identificacao ILIKE %:termo%)")
    List<Base> findByTermoBusca(@Param("termo") String termo);

    boolean existsByCnpj(String cnpj);

    @Query("SELECT COUNT(b) FROM Base b WHERE b.ativo = true")
    long countempreendimentoAtivas();

    @Query("SELECT COUNT(b) FROM Base b WHERE b.ativo = true AND b.tipoBase = :tipoBase")
    long countempreendimentoAtivasByTipo(@Param("tipoBase") TipoBase tipoBase);
}


