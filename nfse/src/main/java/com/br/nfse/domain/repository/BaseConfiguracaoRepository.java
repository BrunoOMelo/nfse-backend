package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.entity.BaseConfiguracao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BaseConfiguracaoRepository extends JpaRepository<BaseConfiguracao, UUID> {

    List<BaseConfiguracao> findByBaseAndAtivoTrue(Base base);

    List<BaseConfiguracao> findByBaseAndCategoriaAndAtivoTrue(Base base, String categoria);

    Optional<BaseConfiguracao> findByBaseAndChaveAndAtivoTrue(Base base, String chave);

    @Query("SELECT bc FROM BaseConfiguracao bc WHERE bc.base = :base AND bc.chave = :chave")
    Optional<BaseConfiguracao> findByBaseAndChave(@Param("base") Base base, @Param("chave") String chave);

    @Query("SELECT bc FROM BaseConfiguracao bc WHERE bc.base = :base AND bc.sensiveis = false AND bc.ativo = true")
    List<BaseConfiguracao> findNaoSensiveisByBase(@Param("base") Base base);

    @Query("SELECT bc FROM BaseConfiguracao bc WHERE bc.base = :base AND bc.categoria = :categoria AND bc.sensiveis = false AND bc.ativo = true")
    List<BaseConfiguracao> findNaoSensiveisByBaseAndCategoria(@Param("base") Base base, @Param("categoria") String categoria);

    @Query("SELECT bc FROM BaseConfiguracao bc WHERE bc.base = :base AND bc.tipoDado = :tipoDado AND bc.ativo = true")
    List<BaseConfiguracao> findByBaseAndTipoDado(@Param("base") Base base, @Param("tipoDado") String tipoDado);

    boolean existsByBaseAndChave(Base base, String chave);

    @Query("SELECT COUNT(bc) FROM BaseConfiguracao bc WHERE bc.base = :base AND bc.ativo = true")
    long countByBase(@Param("base") Base base);

    @Query("SELECT bc.chave FROM BaseConfiguracao bc WHERE bc.base = :base AND bc.ativo = true")
    List<String> findChavesByBase(@Param("base") Base base);

    @Query("SELECT DISTINCT bc.categoria FROM BaseConfiguracao bc WHERE bc.base = :base AND bc.ativo = true")
    List<String> findCategoriasByBase(@Param("base") Base base);
}

