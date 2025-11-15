package com.br.nfse.application.service.impl;

import com.br.nfse.application.service.NfseXmlParserService;
import com.br.nfse.application.mapper.NfseXmlMapper;
import com.br.nfse.application.dto.NfseIngestResponse;
import com.br.nfse.application.dto.DocumentoFiscalDto;
import com.br.nfse.application.dto.NfseDto;
import com.br.nfse.application.mapper.EntityToDtoMapper;
import com.br.nfse.domain.entity.DocumentoFiscal;
import com.br.nfse.domain.entity.Nfse;
import com.br.nfse.domain.repository.DocumentoFiscalRepository;
import com.br.nfse.domain.repository.NfseRepository;
import com.br.nfse.shared.exception.XmlParsingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NfseXmlParserServiceImpl implements NfseXmlParserService {

    private final DocumentoFiscalRepository documentoFiscalRepository;
    private final NfseRepository nfseRepository;
    private final NfseXmlMapper nfseXmlMapper;
    private final EntityToDtoMapper entityToDtoMapper;

    @Override
    @Transactional
    public NfseIngestResponse parseAndPersist(MultipartFile xmlFile) {
        log.info("Iniciando processamento de NFSE - Arquivo: {}", xmlFile.getOriginalFilename());
        
        try (InputStream is = xmlFile.getInputStream()) {
            log.debug("Criando parser XML...");
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            Element root = doc.getDocumentElement();
            log.debug("XML parseado com sucesso. Root element: {}", root.getNodeName());

            UUID id = UUID.randomUUID();
            log.debug("Gerado ID do documento: {}", id);
            
            log.debug("Mapeando DocumentoFiscal...");
            DocumentoFiscal df = nfseXmlMapper.mapDocumentoFiscal(root, id);
            log.debug("DocumentoFiscal mapeado - Chave: {}", df.getChaveAcesso());
            
            log.debug("Mapeando NFSE...");
            Nfse nfse = nfseXmlMapper.mapNfse(root, id);
            log.debug("NFSE mapeada - Valor: {}", nfse.getValorServicos());
            
            log.debug("Salvando no banco de dados...");
            documentoFiscalRepository.save(df);
            nfseRepository.save(nfse);
            log.info("Dados salvos com sucesso no banco");

            log.debug("Convertendo para DTOs...");
            DocumentoFiscalDto dfDto = entityToDtoMapper.toDto(df);
            NfseDto nfseDto = entityToDtoMapper.toDto(nfse);

            NfseIngestResponse resp = new NfseIngestResponse();
            resp.setIdDocFiscal(id);
            resp.setDocumentoFiscal(dfDto);
            resp.setNfse(nfseDto);
            
            log.info("NFSE processada com sucesso - ID: {}", id);
            return resp;
        } catch (Exception e) {
            log.error("Erro ao processar XML de NFSE: {}", e.getMessage(), e);
            throw new XmlParsingException("Falha ao processar XML de NFSE", e);
        }
    }
}


