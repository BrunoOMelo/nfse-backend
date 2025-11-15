package com.br.nfse.application.service.admin;

import com.br.nfse.application.controller.admin.dto.AdminUserBaseView;
import com.br.nfse.application.controller.admin.dto.AdminUserBasesRequest;
import com.br.nfse.application.controller.admin.dto.AdminUserRequest;
import com.br.nfse.application.controller.admin.dto.AdminUserResponse;
import com.br.nfse.application.controller.admin.dto.AdminUserStatusRequest;
import com.br.nfse.application.controller.admin.dto.AdminUserUpdateRequest;
import com.br.nfse.application.service.auth.SessionTokenService;
import com.br.nfse.domain.entity.AuthUser;
import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.entity.UserBase;
import com.br.nfse.domain.entity.UserCredentialAudit;
import com.br.nfse.domain.entity.UserStatus;
import com.br.nfse.domain.repository.AuthUserRepository;
import com.br.nfse.domain.repository.BaseRepository;
import com.br.nfse.domain.repository.UserCredentialAuditRepository;
import com.br.nfse.infrastructure.metrics.AdminMetricsRecorder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.validation.constraints.NotNull;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class UserAdminService {

    private static final Logger logger = LoggerFactory.getLogger(UserAdminService.class);
    private static final int TEMP_PASSWORD_LENGTH = 14;
    private static final String PASSWORD_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#$%&*";
    private static final UUID ROOT_USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final String ROOT_USERNAME = "bruno_melo";

    private final AuthUserRepository authUserRepository;
    private final BaseRepository baseRepository;
    private final SessionTokenService sessionTokenService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final SecureRandom secureRandom;
    private final UserCredentialAuditRepository auditRepository;
    private final ObjectMapper objectMapper;
    private final AdminMetricsRecorder adminMetricsRecorder;

    @Autowired
    public UserAdminService(
        AuthUserRepository authUserRepository,
        BaseRepository baseRepository,
        SessionTokenService sessionTokenService,
        PasswordEncoder passwordEncoder,
        UserCredentialAuditRepository auditRepository,
        ObjectMapper objectMapper,
        AdminMetricsRecorder adminMetricsRecorder
    ) {
        this(
            authUserRepository,
            baseRepository,
            sessionTokenService,
            passwordEncoder,
            Clock.systemUTC(),
            new SecureRandom(),
            auditRepository,
            objectMapper,
            adminMetricsRecorder
        );
    }

    UserAdminService(
        AuthUserRepository authUserRepository,
        BaseRepository baseRepository,
        SessionTokenService sessionTokenService,
        PasswordEncoder passwordEncoder,
        Clock clock,
        SecureRandom secureRandom,
        UserCredentialAuditRepository auditRepository,
        ObjectMapper objectMapper,
        AdminMetricsRecorder adminMetricsRecorder
    ) {
        this.authUserRepository = authUserRepository;
        this.baseRepository = baseRepository;
        this.sessionTokenService = sessionTokenService;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.secureRandom = secureRandom;
        this.auditRepository = auditRepository;
        this.objectMapper = objectMapper;
        this.adminMetricsRecorder = adminMetricsRecorder;
    }

    @Transactional(readOnly = true)
    public Page<AdminUserResponse> searchUsers(
        String status,
        String role,
        String term,
        UUID baseId,
        Pageable pageable
    ) {
        Specification<AuthUser> spec = Specification.where(null);
        if (StringUtils.hasText(status)) {
            UserStatus parsedStatus = parseStatus(status);
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), parsedStatus));
        }
        if (StringUtils.hasText(role)) {
            String normalizedRole = normalizeRole(role);
            spec = spec.and((root, query, cb) -> cb.like(cb.upper(root.get("roles")), "%" + normalizedRole + "%"));
        }
        if (StringUtils.hasText(term)) {
            String like = "%" + term.trim().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("username")), like),
                cb.like(cb.lower(root.get("email")), like),
                cb.like(cb.lower(root.get("fullName")), like)
            ));
        }
        if (baseId != null) {
            spec = spec.and(withBase(baseId));
        }
        Page<AuthUser> page = authUserRepository.findAll(spec, pageable);
        return page.map(user -> toResponse(user, null));
    }

    @Transactional(readOnly = true)
    public AdminUserResponse getUser(UUID id) {
        AuthUser user = authUserRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usu\u00e1rio n\u00e3o encontrado"));
        return toResponse(user, null);
    }

    public AdminUserResponse create(AdminUserRequest request) {
        validateUniqueIdentifiers(request.username(), request.email(), null);
        List<Base> bases = loadBases(request.baseIds());
        if (bases.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usu\u00e1rio deve possuir ao menos uma base vinculada");
        }
        Instant now = clock.instant();
        String normalizedUsername = request.username().trim().toLowerCase(Locale.ROOT);
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        List<String> normalizedRoles = normalizeRoles(request.roles());
        if (isRootUsername(normalizedUsername)) {
            ensureRootRoles(normalizedRoles);
        }
        if (normalizedRoles.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usu\u00e1rio deve possuir ao menos um perfil");
        }
        String temporaryPassword = Optional.ofNullable(request.temporaryPassword())
            .filter(value -> !value.isBlank())
            .orElse(generateTemporaryPassword());

        AuthUser user = new AuthUser();
        user.setUsername(normalizedUsername);
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.phone());
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(String.join(",", normalizedRoles));
        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        user.setLastLoginAt(null);
        user.setPasswordUpdatedAt(now);
        synchronizeAssignments(user, bases, request.primaryBaseId());

        AuthUser saved = authUserRepository.save(user);
        adminMetricsRecorder.recordUserCreated(saved, bases);
        logger.info("Gest\u00e3o de usu\u00e1rios - usu\u00e1rio criado userId={}", saved.getId());
        Map<String, Object> details = new HashMap<>();
        details.put("roles", normalizedRoles);
        details.put("baseIds", bases.stream().map(Base::getId).toList());
        details.put("primaryBaseId", request.primaryBaseId());
        recordAudit(saved, "CRIACAO", details);
        return toResponse(saved, temporaryPassword);
    }

    public AdminUserResponse update(UUID id, AdminUserUpdateRequest request) {
        AuthUser user = authUserRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usu\u00e1rio n\u00e3o encontrado"));
        validateUniqueIdentifiers(null, request.email(), user);
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        user.setPhone(request.phone());
        List<String> roles = normalizeRoles(request.roles());
        if (isRootUser(user)) {
            ensureRootRoles(roles);
        }
        if (roles.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usu\u00e1rio deve possuir ao menos um perfil");
        }
        user.setRoles(String.join(",", roles));
        AuthUser saved = authUserRepository.save(user);
        adminMetricsRecorder.recordUserUpdated(saved);
        logger.info("Gest\u00e3o de usu\u00e1rios - usu\u00e1rio atualizado userId={}", saved.getId());
        Map<String, Object> details = new HashMap<>();
        details.put("fullName", saved.getFullName());
        details.put("email", saved.getEmail());
        details.put("phone", saved.getPhone());
        details.put("roles", roles);
        recordAudit(saved, "ATUALIZACAO", details);
        return toResponse(saved, null);
    }

    public AdminUserResponse updateBases(UUID id, AdminUserBasesRequest request) {
        AuthUser user = authUserRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usu\u00e1rio n\u00e3o encontrado"));
        List<Base> bases = loadBases(request.baseIds());
        if (bases.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usu\u00e1rio deve possuir ao menos uma base vinculada");
        }
        synchronizeAssignments(user, bases, request.primaryBaseId());
        AuthUser saved = authUserRepository.save(user);
        adminMetricsRecorder.recordUserBases(saved, bases);
        logger.info("Gest\u00e3o de usu\u00e1rios - bases atualizadas userId={}", saved.getId());
        Map<String, Object> details = new HashMap<>();
        details.put("baseIds", bases.stream().map(Base::getId).toList());
        details.put("primaryBaseId", request.primaryBaseId());
        recordAudit(saved, "BASES", details);
        return toResponse(saved, null);
    }

    public AdminUserResponse updateStatus(UUID id, AdminUserStatusRequest request) {
        AuthUser user = authUserRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usu\u00e1rio n\u00e3o encontrado"));
        UserStatus status = parseStatus(request.status());
        if (isRootUser(user) && status != UserStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "N\u00e3o \u00e9 permitido alterar o status do usu\u00e1rio raiz");
        }
        user.setStatus(status);
        AuthUser saved = authUserRepository.save(user);
        adminMetricsRecorder.recordUserStatusChange(saved);
        int revoked = 0;
        if (status == UserStatus.INACTIVE) {
            revoked = sessionTokenService.revokeActiveSessions(saved.getId());
            logger.info("Gest\u00e3o de usu\u00e1rios - usu\u00e1rio inativado userId={} sessoesRevogadas={}", saved.getId(), revoked);
        } else {
            logger.info("Gest\u00e3o de usu\u00e1rios - usu\u00e1rio ativado userId={}", saved.getId());
        }
        Map<String, Object> details = new HashMap<>();
        details.put("status", status.name());
        details.put("revokedSessions", revoked);
        recordAudit(saved, "STATUS", details);
        return toResponse(saved, null);
    }

    private void validateUniqueIdentifiers(String username, String email, AuthUser current) {
        if (username != null) {
            String normalized = username.trim().toLowerCase(Locale.ROOT);
            boolean exists = authUserRepository.existsByUsernameIgnoreCase(normalized);
            if (exists && (current == null || !normalized.equals(current.getUsername()))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome de usu\u00e1rio j\u00e1 cadastrado");
            }
        }
        if (email != null) {
            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
            boolean existsEmail = authUserRepository.existsByEmail(normalizedEmail);
            if (existsEmail && (current == null || !normalizedEmail.equals(current.getEmail()))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail j\u00e1 cadastrado");
            }
        }
    }

    private List<Base> loadBases(Collection<UUID> requestedIds) {
        if (requestedIds == null) {
            return List.of();
        }
        List<UUID> uniqueIds = new ArrayList<>(new LinkedHashSet<>(requestedIds));
        if (uniqueIds.isEmpty()) {
            return List.of();
        }
        Map<UUID, Base> bases = baseRepository.findAllById(uniqueIds).stream()
            .collect(Collectors.toMap(Base::getId, Function.identity()));
        List<Base> resolved = new ArrayList<>();
        for (UUID id : uniqueIds) {
            Base base = bases.get(id);
            if (base == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Base n\u00e3o encontrada: " + id);
            }
            if (!Boolean.TRUE.equals(base.getAtivo())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Base inativa: " + id);
            }
            resolved.add(base);
        }
        return resolved;
    }

    private void synchronizeAssignments(AuthUser user, List<Base> bases, UUID primaryBaseId) {
        Map<UUID, Base> baseById = bases.stream()
            .collect(Collectors.toMap(Base::getId, Function.identity(), (first, duplicate) -> first, java.util.LinkedHashMap::new));
        UUID resolvedPrimary = resolvePrimaryBaseId(primaryBaseId, baseById.keySet());
        Instant now = clock.instant();

        // finalize removed assignments
        user.getBaseLinks().stream()
            .filter(UserBase::isActive)
            .filter(link -> !baseById.containsKey(link.getBase().getId()))
            .forEach(link -> {
                link.setEndAt(now);
                link.setPrimaryAssignment(false);
            });

        Map<UUID, UserBase> activeAssignments = user.getBaseLinks().stream()
            .filter(UserBase::isActive)
            .collect(Collectors.toMap(link -> link.getBase().getId(), Function.identity()));

        for (UUID baseId : baseById.keySet()) {
            boolean primary = Objects.equals(baseId, resolvedPrimary);
            UserBase existing = activeAssignments.get(baseId);
            if (existing != null) {
                existing.setPrimaryAssignment(primary);
                continue;
            }
            UserBase newAssignment = new UserBase();
            newAssignment.setUser(user);
            newAssignment.setBase(baseById.get(baseId));
            newAssignment.setPrimaryAssignment(primary);
            newAssignment.setStartAt(now);
            user.getBaseLinks().add(newAssignment);
        }
    }

    private UUID resolvePrimaryBaseId(UUID requestedPrimary, Collection<UUID> candidateIds) {
        if (requestedPrimary != null && candidateIds.contains(requestedPrimary)) {
            return requestedPrimary;
        }
        return candidateIds.stream().findFirst().orElse(null);
    }

    private List<String> normalizeRoles(List<String> roles) {
        if (roles == null) {
            return new ArrayList<>();
        }
        return roles.stream()
            .filter(StringUtils::hasText)
            .map(this::normalizeRole)
            .distinct()
            .collect(Collectors.toCollection(ArrayList::new));
    }

    private String normalizeRole(String role) {
        return role.trim().toUpperCase(Locale.ROOT);
    }

    private UserStatus parseStatus(String status) {
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        for (UserStatus value : UserStatus.values()) {
            if (value.name().equals(normalized) || value.getDatabaseValue().equalsIgnoreCase(normalized)) {
                return value;
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status de usu\u00e1rio inv\u00e1lido: " + status);
    }

    private Specification<AuthUser> withBase(@NotNull UUID baseId) {
        return (root, query, cb) -> {
            query.distinct(true);
            Join<AuthUser, UserBase> link = root.join("baseLinks", JoinType.LEFT);
            return cb.and(
                cb.equal(link.get("base").get("id"), baseId),
                cb.isNull(link.get("endAt"))
            );
        };
    }

    private AdminUserResponse toResponse(AuthUser user, String temporaryPassword) {
        List<AdminUserBaseView> bases = user.getActiveBaseLinks().stream()
            .map(link -> new AdminUserBaseView(
                link.getBase().getId(),
                defaultString(link.getBase().getIdentificacao()),
                defaultString(link.getBase().getNomeFantasia()),
                Boolean.TRUE.equals(link.getBase().getAtivo()),
                link.isPrimaryAssignment()
            )).toList();
        return new AdminUserResponse(
            user.getId(),
            user.getUsername(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getStatus(),
            user.resolveRoles(),
            user.getCreatedAt(),
            user.getLastLoginAt(),
            user.getPasswordUpdatedAt(),
            bases,
            bases.size(),
            temporaryPassword
        );
    }

    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    private String generateTemporaryPassword() {
        StringBuilder builder = new StringBuilder(TEMP_PASSWORD_LENGTH);
        for (int i = 0; i < TEMP_PASSWORD_LENGTH; i++) {
            int index = secureRandom.nextInt(PASSWORD_ALPHABET.length());
            builder.append(PASSWORD_ALPHABET.charAt(index));
        }
        return builder.toString();
    }

    @Transactional(readOnly = true)
    public List<String> listAvailableRoles() {
        List<String> rawValues = authUserRepository.findDistinctRoleValues();
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String rawValue : rawValues) {
            if (!StringUtils.hasText(rawValue)) {
                continue;
            }
            String[] parts = rawValue.split(",");
            for (String part : parts) {
                String role = normalizeRole(part);
                if (StringUtils.hasText(role)) {
                    normalized.add(role);
                }
            }
        }
        ensureRootRoles(normalized);
        return List.copyOf(normalized);
    }

    private boolean isRootUsername(String username) {
        return StringUtils.hasText(username) && ROOT_USERNAME.equalsIgnoreCase(username.trim());
    }

    private boolean isRootUser(AuthUser user) {
        if (user == null) {
            return false;
        }
        if (ROOT_USER_ID.equals(user.getId())) {
            return true;
        }
        return isRootUsername(user.getUsername());
    }

    private void ensureRootRoles(Collection<String> roles) {
        if (!roles.contains("ADMIN")) {
            roles.add("ADMIN");
        }
        if (!roles.contains("SUPER_ADMIN")) {
            roles.add("SUPER_ADMIN");
        }
    }

    private void recordAudit(AuthUser target, String action, Map<String, ?> details) {
        if (target == null || target.getId() == null) {
            return;
        }
        UserCredentialAudit audit = new UserCredentialAudit();
        audit.setUserId(target.getId());
        audit.setActorId(resolveActorId());
        audit.setAction(action);
        audit.setDetails(writeDetails(details));
        auditRepository.save(audit);
    }

    private UUID resolveActorId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            String subject = jwtAuthenticationToken.getToken().getSubject();
            return parseUuid(subject);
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

    private String writeDetails(Map<String, ?> details) {
        if (details == null || details.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(details);
        } catch (JsonProcessingException exception) {
            logger.warn("Falha ao serializar auditoria de usu\u00e1rio: {}", exception.getMessage());
            return null;
        }
    }
}


