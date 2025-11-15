package com.br.nfse.application.controller;

import com.br.nfse.application.dto.BaseConfiguracaoDto;
import com.br.nfse.application.dto.BaseConfiguracaoRequestDto;
import com.br.nfse.application.service.BaseConfiguracaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bases/{baseId}/configurations")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class BaseConfiguracaoController {

    private final BaseConfiguracaoService baseConfiguracaoService;

    @PostMapping
    public ResponseEntity<BaseConfiguracaoDto> createConfiguration(
            @PathVariable UUID baseId, 
            @RequestBody BaseConfiguracaoRequestDto request) {
        request.setBaseId(baseId);
        BaseConfiguracaoDto configuracao = baseConfiguracaoService.createConfiguration(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(configuracao);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseConfiguracaoDto> findById(@PathVariable UUID id) {
        return baseConfiguracaoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<BaseConfiguracaoDto>> findByBase(@PathVariable UUID baseId) {
        List<BaseConfiguracaoDto> configuracoes = baseConfiguracaoService.findByBase(baseId);
        return ResponseEntity.ok(configuracoes);
    }

    @GetMapping("/category/{categoria}")
    public ResponseEntity<List<BaseConfiguracaoDto>> findByCategory(
            @PathVariable UUID baseId, 
            @PathVariable String categoria) {
        List<BaseConfiguracaoDto> configuracoes = baseConfiguracaoService.findByBaseAndCategory(baseId, categoria);
        return ResponseEntity.ok(configuracoes);
    }

    @GetMapping("/key/{chave}")
    public ResponseEntity<BaseConfiguracaoDto> findByKey(
            @PathVariable UUID baseId, 
            @PathVariable String chave) {
        return baseConfiguracaoService.findByBaseAndKey(baseId, chave)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/non-sensitive")
    public ResponseEntity<List<BaseConfiguracaoDto>> findNonSensitive(@PathVariable UUID baseId) {
        List<BaseConfiguracaoDto> configuracoes = baseConfiguracaoService.findNonSensitiveByBase(baseId);
        return ResponseEntity.ok(configuracoes);
    }

    @GetMapping("/non-sensitive/category/{categoria}")
    public ResponseEntity<List<BaseConfiguracaoDto>> findNonSensitiveByCategory(
            @PathVariable UUID baseId, 
            @PathVariable String categoria) {
        List<BaseConfiguracaoDto> configuracoes = baseConfiguracaoService.findNonSensitiveByBaseAndCategory(baseId, categoria);
        return ResponseEntity.ok(configuracoes);
    }

    @GetMapping("/data-type/{tipoDado}")
    public ResponseEntity<List<BaseConfiguracaoDto>> findByDataType(
            @PathVariable UUID baseId, 
            @PathVariable String tipoDado) {
        List<BaseConfiguracaoDto> configuracoes = baseConfiguracaoService.findByBaseAndDataType(baseId, tipoDado);
        return ResponseEntity.ok(configuracoes);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> findCategories(@PathVariable UUID baseId) {
        List<String> categorias = baseConfiguracaoService.findCategoriesByBase(baseId);
        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/keys")
    public ResponseEntity<List<String>> findKeys(@PathVariable UUID baseId) {
        List<String> chaves = baseConfiguracaoService.findKeysByBase(baseId);
        return ResponseEntity.ok(chaves);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseConfiguracaoDto> updateConfiguration(
            @PathVariable UUID id, 
            @RequestBody BaseConfiguracaoRequestDto request) {
        BaseConfiguracaoDto configuracao = baseConfiguracaoService.updateConfiguration(id, request);
        return ResponseEntity.ok(configuracao);
    }

    @PatchMapping("/key/{chave}/value")
    public ResponseEntity<BaseConfiguracaoDto> updateConfigurationValue(
            @PathVariable UUID baseId, 
            @PathVariable String chave, 
            @RequestParam String valor) {
        BaseConfiguracaoDto configuracao = baseConfiguracaoService.updateConfigurationValue(baseId, chave, valor);
        return ResponseEntity.ok(configuracao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConfiguration(@PathVariable UUID id) {
        baseConfiguracaoService.deleteConfiguration(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<BaseConfiguracaoDto> activateConfiguration(@PathVariable UUID id) {
        BaseConfiguracaoDto configuracao = baseConfiguracaoService.activateConfiguration(id);
        return ResponseEntity.ok(configuracao);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<BaseConfiguracaoDto> deactivateConfiguration(@PathVariable UUID id) {
        BaseConfiguracaoDto configuracao = baseConfiguracaoService.deactivateConfiguration(id);
        return ResponseEntity.ok(configuracao);
    }

    @GetMapping("/statistics/count")
    public ResponseEntity<Long> countConfigurations(@PathVariable UUID baseId) {
        long count = baseConfiguracaoService.countConfigurationsByBase(baseId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/check-key/{chave}")
    public ResponseEntity<Boolean> checkKey(@PathVariable UUID baseId, @PathVariable String chave) {
        boolean exists = baseConfiguracaoService.existsConfiguration(baseId, chave);
        return ResponseEntity.ok(exists);
    }
}
