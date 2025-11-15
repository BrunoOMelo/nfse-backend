package com.br.nfse.application.controller;

import com.br.nfse.application.service.CteXmlParserService;
import com.br.nfse.application.service.NfseXmlParserService;
import com.br.nfse.application.service.ComprehensiveCteExtractorService;
import com.br.nfse.application.mapper.EntityToDtoMapper;
import com.br.nfse.application.dto.CteDto;
import com.br.nfse.domain.entity.Cte;
import com.br.nfse.domain.repository.CteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/documentos-fiscais")
@RequiredArgsConstructor
public class DocumentoFiscalController {

    private final NfseXmlParserService nfseXmlParserService;
    private final CteXmlParserService cteXmlParserService;
    private final ComprehensiveCteExtractorService comprehensiveCteExtractorService;
    private final CteRepository cteRepository;
    private final EntityToDtoMapper entityToDtoMapper;

    @PostMapping(path = "/nfse/upload", consumes = {"multipart/form-data"})
    public ResponseEntity<Map<String, Object>> uploadNfse(@RequestParam("file") MultipartFile file) {
        log.info("=== INÃCIO UPLOAD NFSE ===");
        log.info("Arquivo recebido: {} ({} bytes)", file.getOriginalFilename(), file.getSize());
        log.info("Content-Type: {}", file.getContentType());
        
        try {
            var response = nfseXmlParserService.parseAndPersist(file);
            log.info("NFSE processada com sucesso. ID: {}", response.getIdDocFiscal());
            
            return ResponseEntity.ok(Map.of(
                "tipoDocumento", "NFSE",
                "documentoFiscal", response.getDocumentoFiscal(),
                "nfse", response.getNfse(),
                "sucesso", true,
                "mensagem", "NFSE processada com sucesso"
            ));
        } catch (Exception e) {
            log.error("Erro ao processar NFSE: {}", e.getMessage(), e);
            throw e;
        } finally {
            log.info("=== FIM UPLOAD NFSE ===");
        }
    }

    @PostMapping(path = "/cte/upload", consumes = {"multipart/form-data"})
    public ResponseEntity<Map<String, Object>> uploadCte(@RequestParam("file") MultipartFile file) {
        log.info("=== INÃCIO UPLOAD CT-E ===");
        log.info("Arquivo recebido: {} ({} bytes)", file.getOriginalFilename(), file.getSize());
        log.info("Content-Type: {}", file.getContentType());
        
        try {
            var response = cteXmlParserService.parseAndPersist(file);
            var cte = response.getCte();
            log.info("CT-e processado com sucesso. ID CTE: {}", cte != null ? cte.getIdCte() : null);
            
            return ResponseEntity.ok(Map.of(
                "tipoDocumento", "CTE",
                "cte", response.getCte(),
                "sucesso", true,
                "mensagem", "CT-e processado com sucesso"
            ));
        } catch (Exception e) {
            log.error("Erro ao processar CT-e: {}", e.getMessage(), e);
            throw e;
        } finally {
            log.info("=== FIM UPLOAD CT-E ===");
        }
    }

    @PostMapping(path = "/upload", consumes = {"multipart/form-data"})
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        log.info("=== INÃCIO UPLOAD AUTO-DETECÃ‡ÃƒO ===");
        log.info("Arquivo recebido: {} ({} bytes)", file.getOriginalFilename(), file.getSize());
        
        try {
            // Detectar tipo de documento pelo conteÃºdo do XML
            String fileName = file.getOriginalFilename();
            log.info("Detectando tipo de documento pelo nome: {}", fileName);
            
            if (fileName != null && fileName.toLowerCase().contains("cte")) {
                log.info("Tipo detectado: CT-E");
                return uploadCte(file);
            } else {
                log.info("Tipo detectado: NFSE");
                return uploadNfse(file);
            }
        } catch (Exception e) {
            log.error("Erro na auto-detecÃ§Ã£o: {}", e.getMessage(), e);
            throw e;
        } finally {
            log.info("=== FIM UPLOAD AUTO-DETECÃ‡ÃƒO ===");
        }
    }

    @GetMapping("/cte")
    public ResponseEntity<Page<Cte>> listCtes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dataEmissaoCte") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        log.info("=== LISTAGEM CT-ES ===");
        log.info("PÃ¡gina: {}, Tamanho: {}, OrdenaÃ§Ã£o: {} {}", page, size, sortBy, sortDir);
        
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Cte> ctes = cteRepository.findAll(pageable);
            
            log.info("Encontrados {} CT-es", ctes.getTotalElements());
            return ResponseEntity.ok(ctes);
        } catch (Exception e) {
            log.error("Erro ao listar CT-es: {}", e.getMessage(), e);
            throw e;
        } finally {
            log.info("=== FIM LISTAGEM CT-ES ===");
        }
    }

    @GetMapping("/cte/{id}")
    public ResponseEntity<CteDto> getCteById(@PathVariable UUID id) {
        log.info("=== BUSCAR CT-E POR ID ===");
        log.info("ID: {}", id);
        
        try {
            Optional<Cte> cteOpt = cteRepository.findById(id);
            if (cteOpt.isEmpty()) {
                log.warn("CT-e nÃ£o encontrada com ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            
            Cte cte = cteOpt.get();
            CteDto cteDto = entityToDtoMapper.toCteDto(cte);
            
            log.info("CT-e encontrada: {} - SÃ©rie {}", cteDto.getNumeroCte(), cteDto.getSerieCte());
            return ResponseEntity.ok(cteDto);
        } catch (Exception e) {
            log.error("Erro ao buscar CT-e: {}", e.getMessage(), e);
            throw e;
        } finally {
            log.info("=== FIM BUSCA CT-E ===");
        }
    }

    @GetMapping("/cte/{id}/detalhes")
    public ResponseEntity<Map<String, Object>> getCteDetalhes(@PathVariable UUID id) {
        log.info("=== BUSCAR DETALHES COMPLETOS CT-E POR ID ===");
        log.info("ID: {}", id);
        
        try {
            // Usar o novo serviÃ§o de extraÃ§Ã£o completa
            Map<String, Object> detalhes = comprehensiveCteExtractorService.extractComprehensiveCteData(id);
            
            log.info("Detalhes completos CT-e extraÃ­dos com sucesso para ID: {} - {} campos", id, detalhes.size());
            return ResponseEntity.ok(detalhes);
        } catch (Exception e) {
            log.error("Erro ao buscar detalhes completos CT-e: {}", e.getMessage(), e);
            throw e;
        } finally {
            log.info("=== FIM BUSCA DETALHES COMPLETOS CT-E ===");
        }
    }
}
