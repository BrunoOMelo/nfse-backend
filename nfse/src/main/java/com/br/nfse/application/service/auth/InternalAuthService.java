package com.br.nfse.application.service.auth;

import com.br.nfse.domain.entity.AuthUser;
import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.entity.UserBase;
import com.br.nfse.domain.entity.UserStatus;
import com.br.nfse.domain.repository.AuthUserRepository;
import com.br.nfse.infrastructure.security.InternalAuthProperties;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

@Service
public class InternalAuthService {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final InternalAuthProperties properties;
    private final Clock clock;
    private final SessionTokenService sessionTokenService;

    @org.springframework.beans.factory.annotation.Autowired
    public InternalAuthService(
        AuthUserRepository authUserRepository,
        PasswordEncoder passwordEncoder,
        JwtEncoder jwtEncoder,
        InternalAuthProperties properties,
        SessionTokenService sessionTokenService
    ) {
        this(authUserRepository, passwordEncoder, jwtEncoder, properties, sessionTokenService, Clock.systemUTC());
    }

    InternalAuthService(
        AuthUserRepository authUserRepository,
        PasswordEncoder passwordEncoder,
        JwtEncoder jwtEncoder,
        InternalAuthProperties properties,
        SessionTokenService sessionTokenService,
        Clock clock
    ) {
        this.authUserRepository = authUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
        this.sessionTokenService = sessionTokenService;
        this.clock = clock;
    }

    public LoginResult authenticate(String username, String password) {
        AuthUser user = authUserRepository.findByUsername(username)
            .orElseThrow(() -> new AuthenticationException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));
        ensureUserIsActive(user);
        boolean passwordMatches = passwordEncoder.matches(password, user.getPasswordHash())
            || Objects.equals(password, user.getPasswordHash());
        if (!passwordMatches) {
            throw new AuthenticationException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }
        boolean passwordUpdated = false;
        if (!user.getPasswordHash().startsWith("$2")) {
            user.setPasswordHash(passwordEncoder.encode(password));
            passwordUpdated = true;
        }
        List<String> roles = user.resolveRoles();
        if (roles.isEmpty()) {
            throw new AuthenticationException(HttpStatus.FORBIDDEN, "Usuário sem perfil atribuídos");
        }
        List<UserBase> activeAssignments = user.getActiveBaseLinks().stream()
            .filter(link -> link.getBase() != null && Boolean.TRUE.equals(link.getBase().getAtivo()))
            .toList();
        if (activeAssignments.isEmpty()) {
            throw new AuthenticationException(HttpStatus.FORBIDDEN, "Usuário sem empreendimento vinculadas");
        }
        UserBase selectedAssignment = selectPrimaryAssignment(activeAssignments);
        UUID tenantId = selectedAssignment.getBase().getId();
        SessionTokenService.IssuedSession session = sessionTokenService.issueSession(user, tenantId);
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plus(properties.jwt().expirationMinutes(), ChronoUnit.MINUTES);
        user.setLastLoginAt(issuedAt);
        if (passwordUpdated) {
            user.setPasswordUpdatedAt(issuedAt);
        }
        authUserRepository.save(user);
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(properties.jwt().issuer())
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .subject(user.getId().toString())
            .claim("username", user.getUsername())
            .claim("full_name", user.getFullName())
            .claim("email", user.getEmail())
            .claim("telefone", user.getPhone())
            .claim("usuario_status", user.getStatus().getDatabaseValue())
            .claim("perfil", roles)
            .claim("id_empreendimento", tenantId)
            .claim("empreendimento_ativo", tenantId)
            .claim("empreendimento", activeAssignments.stream()
                .map(link -> link.getBase().getId().toString())
                .toList())
            .claim("empreendimento", activeAssignments.stream()
                .map(this::mapBaseClaim)
                .collect(Collectors.toList()))
            .claim("session_id", session.id().toString())
            .build();
        JwtEncoderParameters parameters = JwtEncoderParameters.from(
            JwsHeader.with(MacAlgorithm.HS256).build(),
            claims
        );
        Jwt jwt = jwtEncoder.encode(parameters);
        return new LoginResult(
            jwt.getTokenValue(),
            expiresAt,
            user,
            session.id().toString(),
            roles,
            session.token(),
            session.expiresAt()
        );
    }

    private void ensureUserIsActive(AuthUser user) {
        UserStatus status = Optional.ofNullable(user.getStatus()).orElse(UserStatus.ACTIVE);
        if (status == UserStatus.INACTIVE) {
            throw new AuthenticationException(HttpStatus.FORBIDDEN, "Usuário inativo");
        }
    }

    private UserBase selectPrimaryAssignment(List<UserBase> assignments) {
        return assignments.stream()
            .filter(UserBase::isPrimaryAssignment)
            .findFirst()
            .orElse(assignments.get(0));
    }

    private Map<String, Object> mapBaseClaim(UserBase assignment) {
        Base base = assignment.getBase();
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", base.getId().toString());
        payload.put("identificacao", defaultString(base.getIdentificacao()));
        payload.put("nomeFantasia", defaultString(base.getNomeFantasia()));
        payload.put("principal", assignment.isPrimaryAssignment());
        payload.put("ativo", Boolean.TRUE.equals(base.getAtivo()));
        return payload;
    }

    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    public record LoginResult(
        String accessToken,
        Instant expiresAt,
        AuthUser user,
        String sessionId,
        List<String> roles,
        String sessionToken,
        Instant sessionExpiresAt
    ) {
    }
}

