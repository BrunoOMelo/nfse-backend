package com.br.nfse.application.service.admin;

import com.br.nfse.application.controller.admin.dto.AdminBaseResponse;
import com.br.nfse.application.controller.admin.dto.AdminBaseStatusRequest;
import com.br.nfse.application.controller.admin.dto.AdminBaseUserSummary;
import com.br.nfse.application.dto.BaseRequestDto;
import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.entity.TipoBase;
import com.br.nfse.domain.entity.UserBase;
import com.br.nfse.domain.entity.UserStatus;
import com.br.nfse.domain.repository.BaseRepository;
import com.br.nfse.domain.repository.UserBaseRepository;
import com.br.nfse.infrastructure.metrics.AdminMetricsRecorder;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BaseAdminService {

    private static final Logger logger = LoggerFactory.getLogger(BaseAdminService.class);

    private final BaseRepository baseRepository;
    private final UserBaseRepository userBaseRepository;
    private final AdminMetricsRecorder adminMetricsRecorder;

    public BaseAdminService(
        BaseRepository baseRepository,
        UserBaseRepository userBaseRepository,
        AdminMetricsRecorder adminMetricsRecorder
    ) {
        this.baseRepository = baseRepository;
        this.userBaseRepository = userBaseRepository;
        this.adminMetricsRecorder = adminMetricsRecorder;
    }

    @Transactional(readOnly = true)
    public Page<AdminBaseResponse> searchempreendimento(
        String term,
        String status,
        String uf,
        String tipo,
        Pageable pageable
    ) {
        Specification<Base> spec = Specification.where(null);
        if (StringUtils.hasText(term)) {
            String like = "%" + term.trim().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("identificacao")), like),
                cb.like(cb.lower(root.get("nomeFantasia")), like),
                cb.like(cb.lower(root.get("razaoSocial")), like),
                cb.like(cb.lower(root.get("cnpj")), like)
            ));
        }
        if (StringUtils.hasText(status)) {
            Boolean active = parseStatus(status);
            spec = spec.and((root, query, cb) -> cb.equal(root.get("ativo"), active));
        }
        if (StringUtils.hasText(uf)) {
            String normalizedUf = uf.trim().toUpperCase(Locale.ROOT);
            spec = spec.and((root, query, cb) -> cb.equal(cb.upper(root.get("uf")), normalizedUf));
        }
        if (StringUtils.hasText(tipo)) {
            TipoBase tipoBase = parseTipoBase(tipo);
            spec = spec.and((root, query, cb) -> cb.equal(root.get("tipoBase"), tipoBase));
        }
        Page<Base> page = baseRepository.findAll(spec, pageable);
        return page.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public AdminBaseResponse getBase(UUID id) {
        Base base = baseRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Base não encontrada"));
        return mapToResponse(base);
    }

    @Transactional(readOnly = true)
    public List<AdminBaseUserSummary> listUsers(UUID baseId) {
        if (!baseRepository.existsById(baseId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Base não encontrada");
        }
        return userBaseRepository.findActiveAssignmentsByBase(baseId).stream()
            .map(this::mapUserSummary)
            .toList();
    }

    @Transactional
    public AdminBaseResponse updateBase(UUID id, BaseRequestDto request) {
        Base base = baseRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Base não encontrada"));
        if (StringUtils.hasText(request.getCnpj())) {
            String sanitized = sanitizeDigits(request.getCnpj());
            String current = Optional.ofNullable(base.getCnpj()).orElse("");
            if (!sanitized.equalsIgnoreCase(current) && baseRepository.existsByCnpj(sanitized)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CNPJ já cadastrado para outra base");
            }
            base.setCnpj(sanitized);
        }
        applyRequest(base, request);
        if (Boolean.FALSE.equals(base.getAtivo())) {
            ensureDeactivationAllowed(id);
        }
        Base saved = baseRepository.save(base);
        adminMetricsRecorder.recordBaseUpdate("update", saved);
        logger.info("Gestão de bases - dados atualizados baseId={} actorId={}", saved.getId(), resolveActorId());
        return mapToResponse(saved);
    }

    @Transactional
    public AdminBaseResponse updateStatus(UUID id, AdminBaseStatusRequest request) {
        Base base = baseRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Base não encontrada"));
        boolean desiredActive = Boolean.TRUE.equals(request.active());
        if (!desiredActive) {
            ensureDeactivationAllowed(id);
        }
        base.setAtivo(desiredActive);
        Base saved = baseRepository.save(base);
        adminMetricsRecorder.recordBaseUpdate(desiredActive ? "activate" : "deactivate", saved);
        logger.info(
            "Gestão de bases - status atualizado baseId={} ativo={} actorId={}",
            saved.getId(),
            desiredActive,
            resolveActorId()
        );
        return mapToResponse(saved);
    }

    private void ensureDeactivationAllowed(UUID baseId) {
        long activeAssignments = userBaseRepository.countByBaseIdAndEndAtIsNull(baseId);
        if (activeAssignments > 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Base possui usuários ativos. Transfira-os antes de desativar."
            );
        }
    }

    private void applyRequest(Base base, BaseRequestDto request) {
        base.setIdentificacao(defaultString(request.getIdentificacao()));
        base.setRazaoSocial(defaultString(request.getRazaoSocial()));
        base.setNomeFantasia(defaultString(request.getNomeFantasia()));
        base.setInscricaoEstadual(defaultString(request.getInscricaoEstadual()));
        base.setInscricaoMunicipal(defaultString(request.getInscricaoMunicipal()));
        if (request.getTipoBase() != null) {
            base.setTipoBase(request.getTipoBase());
        }
        if (request.getAtivo() != null) {
            base.setAtivo(request.getAtivo());
        }
        base.setResponsavelNome(defaultString(request.getResponsavelNome()));
        base.setResponsavelSobrenome(defaultString(request.getResponsavelSobrenome()));
        base.setResponsavelCpf(sanitizeDigits(request.getResponsavelCpf()));
        base.setResponsavelTelefone(defaultString(request.getResponsavelTelefone()));
        base.setResponsavelEmail(defaultString(request.getResponsavelEmail()));
        base.setLogradouro(defaultString(request.getLogradouro()));
        base.setNumero(defaultString(request.getNumero()));
        base.setComplemento(defaultString(request.getComplemento()));
        base.setBairro(defaultString(request.getBairro()));
        base.setMunicipio(defaultString(request.getMunicipio()));
        base.setUf(defaultString(request.getUf()).toUpperCase(Locale.ROOT));
        base.setCep(sanitizeDigits(request.getCep()));
        base.setPais(defaultString(request.getPais()));
        base.setCapacidadeArmazenamento(request.getCapacidadeArmazenamento());
        base.setAreaTotal(request.getAreaTotal());
        base.setLicencaAmbiental(defaultString(request.getLicencaAmbiental()));
        base.setTelefonePrincipal(defaultString(request.getTelefonePrincipal()));
        base.setTelefoneSecundario(defaultString(request.getTelefoneSecundario()));
        base.setEmailPrincipal(defaultString(request.getEmailPrincipal()));
        base.setEmailSecundario(defaultString(request.getEmailSecundario()));
    }

    private AdminBaseResponse mapToResponse(Base base) {
        long users = userBaseRepository.countByBaseIdAndEndAtIsNull(base.getId());
        return new AdminBaseResponse(
            base.getId(),
            base.getIdentificacao(),
            base.getCnpj(),
            base.getRazaoSocial(),
            base.getNomeFantasia(),
            base.getTipoBase(),
            base.getAtivo(),
            base.getUf(),
            base.getMunicipio(),
            base.getResponsavelNome(),
            base.getDataCriacao(),
            base.getDataAtualizacao(),
            users
        );
    }

    private AdminBaseUserSummary mapUserSummary(UserBase assignment) {
        return new AdminBaseUserSummary(
            assignment.getUser().getId(),
            assignment.getUser().getUsername(),
            assignment.getUser().getFullName(),
            assignment.getUser().getEmail(),
            assignment.getUser().resolveRoles(),
            Optional.ofNullable(assignment.getUser().getStatus()).orElse(UserStatus.ACTIVE),
            assignment.isPrimaryAssignment()
        );
    }

    private Boolean parseStatus(String rawStatus) {
        String normalized = rawStatus.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "ATIVO", "ACTIVE", "TRUE" -> Boolean.TRUE;
            case "INATIVO", "INACTIVE", "FALSE" -> Boolean.FALSE;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status de base inválido: " + rawStatus);
        };
    }

    private TipoBase parseTipoBase(String rawTipo) {
        try {
            return TipoBase.valueOf(rawTipo.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de base inválido: " + rawTipo);
        }
    }

    private String defaultString(String value) {
        return value == null ? "" : value.trim();
    }

    private String sanitizeDigits(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.replaceAll("\\D", "");
    }

    private UUID resolveActorId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            return parseUuid(jwtAuthenticationToken.getToken().getSubject());
        }
        return null;
    }

    private UUID parseUuid(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
