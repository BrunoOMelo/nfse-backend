package com.br.nfse.application.service;

import com.br.nfse.application.dto.BaseDto;
import com.br.nfse.application.dto.BaseRequestDto;
import com.br.nfse.application.exception.BaseNotFoundException;
import com.br.nfse.application.exception.DuplicateCnpjException;
import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.entity.TipoBase;
import com.br.nfse.domain.repository.BaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BaseService {

    private final BaseRepository baseRepository;

    public BaseDto createBase(BaseRequestDto request) {
        if (request.getCnpj() != null && baseRepository.existsByCnpj(request.getCnpj())) {
            throw new DuplicateCnpjException("Base with CNPJ " + request.getCnpj() + " already exists");
        }
        
        Base base = new Base();
        mapRequestToEntity(request, base);
        base = baseRepository.save(base);
        return mapEntityToDto(base);
    }

    @Transactional(readOnly = true)
    public Optional<BaseDto> findById(UUID id) {
        return baseRepository.findById(id)
                .map(this::mapEntityToDto);
    }

    @Transactional(readOnly = true)
    public Optional<BaseDto> findByCnpj(String cnpj) {
        return baseRepository.findByCnpj(cnpj)
                .map(this::mapEntityToDto);
    }

    @Transactional(readOnly = true)
    public List<BaseDto> findAll() {
        return baseRepository.findAll().stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaseDto> findActiveempreendimento() {
        return baseRepository.findByAtivoTrue().stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaseDto> findByType(TipoBase tipoBase) {
        return baseRepository.findByTipoBase(tipoBase).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaseDto> findByState(String uf) {
        return baseRepository.findByUf(uf).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaseDto> findByCity(String municipio) {
        return baseRepository.findByMunicipio(municipio).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaseDto> findByStateAndCity(String uf, String municipio) {
        return baseRepository.findByUfAndMunicipio(uf, municipio).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaseDto> searchByTerm(String term) {
        return baseRepository.findByTermoBusca(term).stream()
                .map(this::mapEntityToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<BaseDto> findAllPaginated(Pageable pageable) {
        return baseRepository.findAll(pageable)
                .map(this::mapEntityToDto);
    }

    public BaseDto updateBase(UUID id, BaseRequestDto request) {
        Base base = baseRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + id));
        
        // Check for CNPJ duplication if CNPJ is being updated
        if (request.getCnpj() != null && !request.getCnpj().equals(base.getCnpj()) 
            && baseRepository.existsByCnpj(request.getCnpj())) {
            throw new DuplicateCnpjException("Base with CNPJ " + request.getCnpj() + " already exists");
        }
        
        mapRequestToEntity(request, base);
        base = baseRepository.save(base);
        return mapEntityToDto(base);
    }

    public void deleteBase(UUID id) {
        if (!baseRepository.existsById(id)) {
            throw new BaseNotFoundException("Base not found with ID: " + id);
        }
        baseRepository.deleteById(id);
    }

    public BaseDto activateBase(UUID id) {
        Base base = baseRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + id));
        base.setAtivo(true);
        base = baseRepository.save(base);
        return mapEntityToDto(base);
    }

    public BaseDto deactivateBase(UUID id) {
        Base base = baseRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException("Base not found with ID: " + id));
        base.setAtivo(false);
        base = baseRepository.save(base);
        return mapEntityToDto(base);
    }

    @Transactional(readOnly = true)
    public long countActiveempreendimento() {
        return baseRepository.countempreendimentoAtivas();
    }

    @Transactional(readOnly = true)
    public long countActiveempreendimentoByType(TipoBase tipoBase) {
        return baseRepository.countempreendimentoAtivasByTipo(tipoBase);
    }

    public boolean existsByCnpj(String cnpj) {
        return baseRepository.existsByCnpj(cnpj);
    }

    private void mapRequestToEntity(BaseRequestDto request, Base base) {
        if (request.getIdentificacao() != null) base.setIdentificacao(request.getIdentificacao());
        if (request.getCnpj() != null) base.setCnpj(request.getCnpj());
        if (request.getRazaoSocial() != null) base.setRazaoSocial(request.getRazaoSocial());
        if (request.getNomeFantasia() != null) base.setNomeFantasia(request.getNomeFantasia());
        if (request.getInscricaoEstadual() != null) base.setInscricaoEstadual(request.getInscricaoEstadual());
        if (request.getInscricaoMunicipal() != null) base.setInscricaoMunicipal(request.getInscricaoMunicipal());
        if (request.getTipoBase() != null) base.setTipoBase(request.getTipoBase());
        if (request.getAtivo() != null) base.setAtivo(request.getAtivo());
        
        // Responsible data
        if (request.getResponsavelNome() != null) base.setResponsavelNome(request.getResponsavelNome());
        if (request.getResponsavelSobrenome() != null) base.setResponsavelSobrenome(request.getResponsavelSobrenome());
        if (request.getResponsavelCpf() != null) base.setResponsavelCpf(request.getResponsavelCpf());
        if (request.getResponsavelTelefone() != null) base.setResponsavelTelefone(request.getResponsavelTelefone());
        if (request.getResponsavelEmail() != null) base.setResponsavelEmail(request.getResponsavelEmail());
        
        // Address
        if (request.getLogradouro() != null) base.setLogradouro(request.getLogradouro());
        if (request.getNumero() != null) base.setNumero(request.getNumero());
        if (request.getComplemento() != null) base.setComplemento(request.getComplemento());
        if (request.getBairro() != null) base.setBairro(request.getBairro());
        if (request.getMunicipio() != null) base.setMunicipio(request.getMunicipio());
        if (request.getUf() != null) base.setUf(request.getUf());
        if (request.getCep() != null) base.setCep(request.getCep());
        if (request.getPais() != null) base.setPais(request.getPais());
        
        // Operational data
        if (request.getCapacidadeArmazenamento() != null) base.setCapacidadeArmazenamento(request.getCapacidadeArmazenamento());
        if (request.getAreaTotal() != null) base.setAreaTotal(request.getAreaTotal());
        if (request.getLicencaAmbiental() != null) base.setLicencaAmbiental(request.getLicencaAmbiental());
        
        // Contact data
        if (request.getTelefonePrincipal() != null) base.setTelefonePrincipal(request.getTelefonePrincipal());
        if (request.getTelefoneSecundario() != null) base.setTelefoneSecundario(request.getTelefoneSecundario());
        if (request.getEmailPrincipal() != null) base.setEmailPrincipal(request.getEmailPrincipal());
        if (request.getEmailSecundario() != null) base.setEmailSecundario(request.getEmailSecundario());
    }

    private BaseDto mapEntityToDto(Base base) {
        BaseDto dto = new BaseDto();
        dto.setId(base.getId());
        dto.setIdentificacao(base.getIdentificacao());
        dto.setCnpj(base.getCnpj());
        dto.setRazaoSocial(base.getRazaoSocial());
        dto.setNomeFantasia(base.getNomeFantasia());
        dto.setInscricaoEstadual(base.getInscricaoEstadual());
        dto.setInscricaoMunicipal(base.getInscricaoMunicipal());
        dto.setTipoBase(base.getTipoBase());
        dto.setAtivo(base.getAtivo());
        
        // Responsible data
        dto.setResponsavelNome(base.getResponsavelNome());
        dto.setResponsavelSobrenome(base.getResponsavelSobrenome());
        dto.setResponsavelCpf(base.getResponsavelCpf());
        dto.setResponsavelTelefone(base.getResponsavelTelefone());
        dto.setResponsavelEmail(base.getResponsavelEmail());
        
        // Address
        dto.setLogradouro(base.getLogradouro());
        dto.setNumero(base.getNumero());
        dto.setComplemento(base.getComplemento());
        dto.setBairro(base.getBairro());
        dto.setMunicipio(base.getMunicipio());
        dto.setUf(base.getUf());
        dto.setCep(base.getCep());
        dto.setPais(base.getPais());
        
        // Operational data
        dto.setCapacidadeArmazenamento(base.getCapacidadeArmazenamento());
        dto.setAreaTotal(base.getAreaTotal());
        dto.setLicencaAmbiental(base.getLicencaAmbiental());
        
        // Contact data
        dto.setTelefonePrincipal(base.getTelefonePrincipal());
        dto.setTelefoneSecundario(base.getTelefoneSecundario());
        dto.setEmailPrincipal(base.getEmailPrincipal());
        dto.setEmailSecundario(base.getEmailSecundario());
        
        // Audit data
        dto.setDataCriacao(base.getDataCriacao());
        dto.setDataAtualizacao(base.getDataAtualizacao());
        dto.setUsuarioCriacao(base.getUsuarioCriacao());
        dto.setUsuarioAtualizacao(base.getUsuarioAtualizacao());
        
        return dto;
    }
}
