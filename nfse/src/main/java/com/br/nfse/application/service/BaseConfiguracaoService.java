package com.br.nfse.application.service;

import com.br.nfse.application.dto.BaseConfiguracaoDto;
import com.br.nfse.application.dto.BaseConfiguracaoRequestDto;
import com.br.nfse.application.exception.BaseConfigurationNotFoundException;
import com.br.nfse.application.exception.BaseNotFoundException;
import com.br.nfse.application.exception.DuplicateConfigurationKeyException;
import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.entity.BaseConfiguracao;
import com.br.nfse.domain.repository.BaseConfiguracaoRepository;
import com.br.nfse.domain.repository.BaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BaseConfiguracaoService {

    private final BaseConfiguracaoRepository baseConfiguracaoRepository;
    private final BaseRepository baseRepository;

    public BaseConfiguracaoDto createConfiguration(BaseConfiguracaoRequestDto request) {
        Base base = baseRepository.findById(request.getBaseId())
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + request.getBaseId()));

        // Check for duplicate key
        if (baseConfiguracaoRepository.existsByBaseAndChave(base, request.getChave())) {
            throw new DuplicateConfigurationKeyException("Configuration with key '" + request.getChave() + "' already exists for this base");
        }

        BaseConfiguracao configuracao = new BaseConfiguracao();
        configuracao.setBase(base);
        configuracao.setChave(request.getChave());
        configuracao.setValor(request.getValor());
        configuracao.setTipoDado(request.getTipoDado() != null ? request.getTipoDado() : "STRING");
        configuracao.setDescricao(request.getDescricao());
        configuracao.setCategoria(request.getCategoria() != null ? request.getCategoria() : "SISTEMA");
        configuracao.setSensiveis(request.getSensiveis() != null ? request.getSensiveis() : false);
        configuracao.setAtivo(request.getAtivo() != null ? request.getAtivo() : true);

        configuracao = baseConfiguracaoRepository.save(configuracao);
        return mapEntityToDto(configuracao);
    }

    @Transactional(readOnly = true)
    public Optional<BaseConfiguracaoDto> findById(UUID id) {
        return baseConfiguracaoRepository.findById(id)
                .map(this::mapEntityToDto);
    }

    @Transactional(readOnly = true)
    public List<BaseConfiguracaoDto> findByBase(UUID baseId) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.findByBaseAndAtivoTrue(base).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaseConfiguracaoDto> findByBaseAndCategory(UUID baseId, String categoria) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.findByBaseAndCategoriaAndAtivoTrue(base, categoria).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<BaseConfiguracaoDto> findByBaseAndKey(UUID baseId, String chave) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.findByBaseAndChaveAndAtivoTrue(base, chave)
                .map(this::mapEntityToDto);
    }

    @Transactional(readOnly = true)
    public List<BaseConfiguracaoDto> findNonSensitiveByBase(UUID baseId) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.findNaoSensiveisByBase(base).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaseConfiguracaoDto> findNonSensitiveByBaseAndCategory(UUID baseId, String categoria) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.findNaoSensiveisByBaseAndCategoria(base, categoria).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaseConfiguracaoDto> findByBaseAndDataType(UUID baseId, String tipoDado) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.findByBaseAndTipoDado(base, tipoDado).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> findCategoriesByBase(UUID baseId) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.findCategoriasByBase(base);
    }

    @Transactional(readOnly = true)
    public List<String> findKeysByBase(UUID baseId) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.findChavesByBase(base);
    }

    public BaseConfiguracaoDto updateConfiguration(UUID id, BaseConfiguracaoRequestDto request) {
        BaseConfiguracao configuracao = baseConfiguracaoRepository.findById(id)
                .orElseThrow(() -> new BaseConfigurationNotFoundException("Configuration not found with ID: " + id));

        if (request.getChave() != null) configuracao.setChave(request.getChave());
        if (request.getValor() != null) configuracao.setValor(request.getValor());
        if (request.getTipoDado() != null) configuracao.setTipoDado(request.getTipoDado());
        if (request.getDescricao() != null) configuracao.setDescricao(request.getDescricao());
        if (request.getCategoria() != null) configuracao.setCategoria(request.getCategoria());
        if (request.getSensiveis() != null) configuracao.setSensiveis(request.getSensiveis());
        if (request.getAtivo() != null) configuracao.setAtivo(request.getAtivo());

        configuracao = baseConfiguracaoRepository.save(configuracao);
        return mapEntityToDto(configuracao);
    }

    public BaseConfiguracaoDto updateConfigurationValue(UUID baseId, String chave, String valor) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));

        BaseConfiguracao configuracao = baseConfiguracaoRepository.findByBaseAndChave(base, chave)
                .orElseThrow(() -> new BaseConfigurationNotFoundException("Configuration not found for key: " + chave));

        configuracao.setValor(valor);
        configuracao = baseConfiguracaoRepository.save(configuracao);
        return mapEntityToDto(configuracao);
    }

    public void deleteConfiguration(UUID id) {
        if (!baseConfiguracaoRepository.existsById(id)) {
            throw new BaseConfigurationNotFoundException("Configuration not found with ID: " + id);
        }
        baseConfiguracaoRepository.deleteById(id);
    }

    public BaseConfiguracaoDto activateConfiguration(UUID id) {
        BaseConfiguracao configuracao = baseConfiguracaoRepository.findById(id)
                .orElseThrow(() -> new BaseConfigurationNotFoundException("Configuration not found with ID: " + id));
        configuracao.setAtivo(true);
        configuracao = baseConfiguracaoRepository.save(configuracao);
        return mapEntityToDto(configuracao);
    }

    public BaseConfiguracaoDto deactivateConfiguration(UUID id) {
        BaseConfiguracao configuracao = baseConfiguracaoRepository.findById(id)
                .orElseThrow(() -> new BaseConfigurationNotFoundException("Configuration not found with ID: " + id));
        configuracao.setAtivo(false);
        configuracao = baseConfiguracaoRepository.save(configuracao);
        return mapEntityToDto(configuracao);
    }

    @Transactional(readOnly = true)
    public long countConfigurationsByBase(UUID baseId) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.countByBase(base);
    }

    public boolean existsConfiguration(UUID baseId, String chave) {
        Base base = baseRepository.findById(baseId)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + baseId));
        
        return baseConfiguracaoRepository.existsByBaseAndChave(base, chave);
    }

    private BaseConfiguracaoDto mapEntityToDto(BaseConfiguracao configuracao) {
        BaseConfiguracaoDto dto = new BaseConfiguracaoDto();
        dto.setId(configuracao.getId());
        dto.setBaseId(configuracao.getBase().getId());
        dto.setChave(configuracao.getChave());
        dto.setValor(configuracao.getValor());
        dto.setTipoDado(configuracao.getTipoDado());
        dto.setDescricao(configuracao.getDescricao());
        dto.setCategoria(configuracao.getCategoria());
        dto.setSensiveis(configuracao.getSensiveis());
        dto.setAtivo(configuracao.getAtivo());
        dto.setDataCriacao(configuracao.getDataCriacao());
        dto.setDataAtualizacao(configuracao.getDataAtualizacao());
        dto.setUsuarioCriacao(configuracao.getUsuarioCriacao());
        dto.setUsuarioAtualizacao(configuracao.getUsuarioAtualizacao());
        return dto;
    }
}