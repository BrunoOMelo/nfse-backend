package com.br.nfse.application.service;

import com.br.nfse.application.dto.*;
import com.br.nfse.application.mapper.CteXmlMapper;
import com.br.nfse.application.mapper.EntityToDtoMapper;
import com.br.nfse.domain.entity.Cte;
import com.br.nfse.domain.entity.DocumentoFiscal;
import com.br.nfse.domain.repository.CteRepository;
import com.br.nfse.shared.exception.XmlParsingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.w3c.dom.Element;

import java.util.*;

/**
 * Service to extract comprehensive CT-e data from XML using CteXmlMapper.
 * This service provides all possible data from the XML for complete CT-e reconstruction.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComprehensiveCteExtractorService {

    private final OnDemandCteExtractorService onDemandCteExtractorService;
    private final CteXmlMapper cteXmlMapper;
    private final EntityToDtoMapper entityToDtoMapper;
    private final CteRepository cteRepository;

    /**
     * Extract comprehensive CT-e data from XML for a given CT-e ID.
     * This method extracts ALL possible data from the XML to enable complete CT-e reconstruction.
     */
    public Map<String, Object> extractComprehensiveCteData(UUID idCte) {
        log.info("=== EXTRAINDO DADOS COMPLETOS CT-E ===");
        log.info("ID CT-e: {}", idCte);
        
        try {
            // Buscar CT-e bÃ¡sica do banco
            Optional<Cte> cteOpt = cteRepository.findById(idCte);
            if (cteOpt.isEmpty()) {
                throw new XmlParsingException("CT-e nÃ£o encontrada com ID: " + idCte);
            }
            
            Cte cte = cteOpt.get();
            CteDto cteDto = entityToDtoMapper.toCteDto(cte);
            
            // Carregar XML raiz
            Element xmlRoot = onDemandCteExtractorService.loadCteRootFromDb(idCte);
            
            // Criar um DocumentoFiscal temporÃ¡rio para usar nos mappers
            DocumentoFiscal documentoFiscal = new DocumentoFiscal();
            documentoFiscal.setIdDocFiscal(UUID.randomUUID()); // ID temporÃ¡rio
            
            // Extrair dados completos usando CteXmlMapper
            Map<String, Object> comprehensiveData = new HashMap<>();
            
            // Dados bÃ¡sicos da CT-e
            comprehensiveData.put("cte", cteDto);
            
            // Dados de identificaÃ§Ã£o
            try {
                var identificacao = cteXmlMapper.toCteIdentificacaoEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("identificacao", entityToDtoMapper.toCteIdentificacaoDto(identificacao));
            } catch (Exception e) {
                log.warn("Erro ao extrair identificaÃ§Ã£o: {}", e.getMessage());
            }
            
            // Dados do emitente
            try {
                var emitente = cteXmlMapper.toCteEmitenteEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("emitente", entityToDtoMapper.toCteEmitenteDto(emitente));
            } catch (Exception e) {
                log.warn("Erro ao extrair emitente: {}", e.getMessage());
            }
            
            // Dados do remetente
            try {
                var remetente = cteXmlMapper.toCteRemetenteEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("remetente", entityToDtoMapper.toCteRemetenteDto(remetente));
            } catch (Exception e) {
                log.warn("Erro ao extrair remetente: {}", e.getMessage());
            }
            
            // Dados do destinatÃ¡rio
            try {
                var destinatario = cteXmlMapper.toCteDestinatarioEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("destinatario", entityToDtoMapper.toCteDestinatarioDto(destinatario));
            } catch (Exception e) {
                log.warn("Erro ao extrair destinatÃ¡rio: {}", e.getMessage());
            }
            
            // Dados do expedidor
            try {
                var expedidor = cteXmlMapper.toCteExpedidorEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("expedidor", entityToDtoMapper.toCteExpedidorDto(expedidor));
            } catch (Exception e) {
                log.warn("Erro ao extrair expedidor: {}", e.getMessage());
            }
            
            // Dados do recebedor
            try {
                var recebedor = cteXmlMapper.toCteRecebedorEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("recebedor", entityToDtoMapper.toCteRecebedorDto(recebedor));
            } catch (Exception e) {
                log.warn("Erro ao extrair recebedor: {}", e.getMessage());
            }
            
            // Dados de prestaÃ§Ã£o
            try {
                var prestacao = cteXmlMapper.toCtePrestacaoEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("prestacao", entityToDtoMapper.toCtePrestacaoDto(prestacao));
            } catch (Exception e) {
                log.warn("Erro ao extrair prestaÃ§Ã£o: {}", e.getMessage());
            }
            
            // Componentes de prestaÃ§Ã£o
            try {
                var componentes = cteXmlMapper.toCteComponentePrestacaoEntities(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("componentesPrestacao", componentes.stream()
                    .map(entityToDtoMapper::toCteComponentePrestacaoDto)
                    .collect(java.util.stream.Collectors.toList()));
            } catch (Exception e) {
                log.warn("Erro ao extrair componentes de prestaÃ§Ã£o: {}", e.getMessage());
            }
            
            // Dados de impostos
            try {
                var impostos = cteXmlMapper.toCteImpostosEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("impostos", entityToDtoMapper.toCteImpostosDto(impostos));
            } catch (Exception e) {
                log.warn("Erro ao extrair impostos: {}", e.getMessage());
            }
            
            // Dados de ICMS
            try {
                var icms = cteXmlMapper.toCteIcmsEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("icms", entityToDtoMapper.toCteIcmsDto(icms));
            } catch (Exception e) {
                log.warn("Erro ao extrair ICMS: {}", e.getMessage());
            }
            
            // Dados de carga
            try {
                var carga = cteXmlMapper.toCteCargaEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("carga", entityToDtoMapper.toCteCargaDto(carga));
            } catch (Exception e) {
                log.warn("Erro ao extrair carga: {}", e.getMessage());
            }
            
            // Quantidades de carga
            try {
                var quantidades = cteXmlMapper.toCteCargaQuantidadeEntities(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("quantidadesCarga", quantidades.stream()
                    .map(entityToDtoMapper::toCteCargaQuantidadeDto)
                    .collect(java.util.stream.Collectors.toList()));
            } catch (Exception e) {
                log.warn("Erro ao extrair quantidades de carga: {}", e.getMessage());
            }
            
            // Dados do modal aÃ©reo
            try {
                var modalAereo = cteXmlMapper.toCteModalAereoEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("modalAereo", entityToDtoMapper.toCteModalAereoDto(modalAereo));
            } catch (Exception e) {
                log.warn("Erro ao extrair modal aÃ©reo: {}", e.getMessage());
            }
            
            // Dados de fluxo
            try {
                var fluxos = cteXmlMapper.toCteFluxoEntities(xmlRoot, documentoFiscal.getIdDocFiscal());
                comprehensiveData.put("fluxos", fluxos.stream()
                    .map(entityToDtoMapper::toCteFluxoDto)
                    .collect(java.util.stream.Collectors.toList()));
            } catch (Exception e) {
                log.warn("Erro ao extrair fluxos: {}", e.getMessage());
            }
            
            // Documentos anexos
            try {
                var documentos = cteXmlMapper.toCteDocumentoAnexoEntities(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("documentosAnexos", documentos.stream()
                    .map(entityToDtoMapper::toCteDocumentoAnexoDto)
                    .collect(java.util.stream.Collectors.toList()));
            } catch (Exception e) {
                log.warn("Erro ao extrair documentos anexos: {}", e.getMessage());
            }
            
            // AutorizaÃ§Ãµes
            try {
                var autorizacoes = cteXmlMapper.toCteAutorizacaoEntities(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("autorizacoes", autorizacoes.stream()
                    .map(entityToDtoMapper::toCteAutorizacaoDto)
                    .collect(java.util.stream.Collectors.toList()));
            } catch (Exception e) {
                log.warn("Erro ao extrair autorizaÃ§Ãµes: {}", e.getMessage());
            }
            
            // Complementos
            try {
                var complementos = cteXmlMapper.toCteComplementosEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("complementos", entityToDtoMapper.toCteComplementosDto(complementos));
            } catch (Exception e) {
                log.warn("Erro ao extrair complementos: {}", e.getMessage());
            }
            
            // Protocolo
            try {
                var protocolo = cteXmlMapper.toCteProtocoloEntity(xmlRoot, documentoFiscal.getIdDocFiscal(), documentoFiscal);
                comprehensiveData.put("protocolo", entityToDtoMapper.toCteProtocoloDto(protocolo));
            } catch (Exception e) {
                log.warn("Erro ao extrair protocolo: {}", e.getMessage());
            }
            
            // Percurso
            try {
                if (cte.getPercurso() != null && !cte.getPercurso().isEmpty()) {
                    var percursosDto = cte.getPercurso().stream()
                        .map(entityToDtoMapper::toCtePercursoDto)
                        .collect(java.util.stream.Collectors.toList());
                    comprehensiveData.put("percurso", percursosDto);
                }
            } catch (Exception e) {
                log.warn("Erro ao extrair percurso: {}", e.getMessage());
            }
            
            // Metadados
            comprehensiveData.put("xmlDisponivel", true);
            comprehensiveData.put("xmlRoot", xmlRoot.getNodeName());
            comprehensiveData.put("timestampExtracao", new Date());
            comprehensiveData.put("totalCamposExtraidos", comprehensiveData.size());
            
            log.info("Dados completos CT-e extraÃ­dos com sucesso para ID: {} - {} campos", idCte, comprehensiveData.size());
            return comprehensiveData;
            
        } catch (Exception e) {
            log.error("Erro ao extrair dados completos CT-e: {}", e.getMessage(), e);
            throw new XmlParsingException("Erro ao extrair dados completos: " + e.getMessage(), e);
        } finally {
            log.info("=== FIM EXTRAÃ‡ÃƒO DADOS COMPLETOS CT-E ===");
        }
    }
}
