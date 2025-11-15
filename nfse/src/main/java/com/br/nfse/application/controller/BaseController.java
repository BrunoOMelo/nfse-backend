package com.br.nfse.application.controller;

import com.br.nfse.application.dto.BaseDto;
import com.br.nfse.application.dto.BaseRequestDto;
import com.br.nfse.application.service.BaseService;
import com.br.nfse.domain.entity.TipoBase;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bases")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class BaseController {

    private final BaseService baseService;

    @PostMapping
    public ResponseEntity<BaseDto> createBase(@RequestBody BaseRequestDto request) {
        BaseDto base = baseService.createBase(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(base);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseDto> findById(@PathVariable UUID id) {
        return baseService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cnpj/{cnpj}")
    public ResponseEntity<BaseDto> findByCnpj(@PathVariable String cnpj) {
        return baseService.findByCnpj(cnpj)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<BaseDto>> findAll() {
        List<BaseDto> empreendimento = baseService.findAll();
        return ResponseEntity.ok(empreendimento);
    }

    @GetMapping("/active")
    public ResponseEntity<List<BaseDto>> findActiveempreendimento() {
        List<BaseDto> empreendimento = baseService.findActiveempreendimento();
        return ResponseEntity.ok(empreendimento);
    }

    @GetMapping("/type/{tipoBase}")
    public ResponseEntity<List<BaseDto>> findByType(@PathVariable TipoBase tipoBase) {
        List<BaseDto> empreendimento = baseService.findByType(tipoBase);
        return ResponseEntity.ok(empreendimento);
    }

    @GetMapping("/state/{uf}")
    public ResponseEntity<List<BaseDto>> findByState(@PathVariable String uf) {
        List<BaseDto> empreendimento = baseService.findByState(uf);
        return ResponseEntity.ok(empreendimento);
    }

    @GetMapping("/city/{municipio}")
    public ResponseEntity<List<BaseDto>> findByCity(@PathVariable String municipio) {
        List<BaseDto> empreendimento = baseService.findByCity(municipio);
        return ResponseEntity.ok(empreendimento);
    }

    @GetMapping("/location")
    public ResponseEntity<List<BaseDto>> findByStateAndCity(
            @RequestParam String uf, 
            @RequestParam String municipio) {
        List<BaseDto> empreendimento = baseService.findByStateAndCity(uf, municipio);
        return ResponseEntity.ok(empreendimento);
    }

    @GetMapping("/search")
    public ResponseEntity<List<BaseDto>> searchByTerm(@RequestParam String term) {
        List<BaseDto> empreendimento = baseService.searchByTerm(term);
        return ResponseEntity.ok(empreendimento);
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<BaseDto>> findAllPaginated(Pageable pageable) {
        Page<BaseDto> empreendimento = baseService.findAllPaginated(pageable);
        return ResponseEntity.ok(empreendimento);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseDto> updateBase(@PathVariable UUID id, @RequestBody BaseRequestDto request) {
        BaseDto base = baseService.updateBase(id, request);
        return ResponseEntity.ok(base);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBase(@PathVariable UUID id) {
        baseService.deleteBase(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<BaseDto> activateBase(@PathVariable UUID id) {
        BaseDto base = baseService.activateBase(id);
        return ResponseEntity.ok(base);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<BaseDto> deactivateBase(@PathVariable UUID id) {
        BaseDto base = baseService.deactivateBase(id);
        return ResponseEntity.ok(base);
    }

    @GetMapping("/statistics/count")
    public ResponseEntity<Long> countActiveempreendimento() {
        long count = baseService.countActiveempreendimento();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/statistics/count/{tipoBase}")
    public ResponseEntity<Long> countActiveempreendimentoByType(@PathVariable TipoBase tipoBase) {
        long count = baseService.countActiveempreendimentoByType(tipoBase);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/check-cnpj/{cnpj}")
    public ResponseEntity<Boolean> checkCnpj(@PathVariable String cnpj) {
        boolean exists = baseService.existsByCnpj(cnpj);
        return ResponseEntity.ok(exists);
    }
}

