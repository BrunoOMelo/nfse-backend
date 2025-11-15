package com.br.nfse.domain.repository;

import com.br.nfse.domain.entity.XmlEntrada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface XmlEntradaRepository extends JpaRepository<XmlEntrada, UUID> {
    List<XmlEntrada> findByIdCte(UUID idCte);
    List<XmlEntrada> findByTipoDocumento(String tipoDocumento);
    List<XmlEntrada> findByStatusProcessamento(String statusProcessamento);
    Optional<XmlEntrada> findByHashArquivo(String hashArquivo);
    List<XmlEntrada> findByTipoDocumentoAndStatusProcessamento(String tipoDocumento, String statusProcessamento);
}
