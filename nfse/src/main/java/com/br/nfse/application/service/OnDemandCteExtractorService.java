package com.br.nfse.application.service;

import com.br.nfse.application.mapper.CteXmlMapper;
import com.br.nfse.domain.entity.XmlEntrada;
import com.br.nfse.domain.repository.XmlEntradaRepository;
import com.br.nfse.shared.exception.XmlParsingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Service to extract CT-e details on-demand directly from XML stored in xml_entrada,
 * reusing CteXmlMapper parsing logic. This enables a lean DB schema while still
 * allowing rich detail retrieval when needed.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnDemandCteExtractorService {

    private final XmlEntradaRepository xmlEntradaRepository;
    private final CteXmlMapper cteXmlMapper;

    /**
     * Loads the CT-e XML root element from xml_entrada by id_cte.
     */
    public Element loadCteRootFromDb(UUID idCte) {
        var entradas = xmlEntradaRepository.findByIdCte(idCte);
        if (entradas == null || entradas.isEmpty()) {
            throw new XmlParsingException("XML nÃ£o encontrado para id_cte: " + idCte);
        }

        // Selecionar o XML mais recente por dataUpload
        XmlEntrada xmlEntrada = entradas.stream()
            .filter(e -> e.getConteudoXml() != null && !e.getConteudoXml().isBlank())
            .max(java.util.Comparator.comparing(XmlEntrada::getDataUpload, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())))
            .orElse(entradas.get(0));

        String xml = xmlEntrada.getConteudoXml();
        if (xml == null || xml.isBlank()) {
            throw new XmlParsingException("ConteÃºdo XML vazio para id_cte: " + idCte);
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            // ConteÃºdo estÃ¡ armazenado como texto; parse direto em UTF-8
            try (ByteArrayInputStream in = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))) {
                Document document = builder.parse(in);
                return document.getDocumentElement();
            }
        } catch (Exception e) {
            log.error("Erro ao parsear XML do banco: {}", e.getMessage(), e);
            throw new XmlParsingException("Erro ao parsear XML armazenado: " + e.getMessage(), e);
        }
    }
}


