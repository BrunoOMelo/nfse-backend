package com.br.nfse.application.controller;

import com.br.nfse.application.controller.auth.dto.LoginRequest;
import com.br.nfse.application.controller.auth.dto.LoginResponse;
import com.br.nfse.application.controller.auth.dto.SessionResponse;
import com.br.nfse.application.controller.auth.dto.UserSessionView;
import com.br.nfse.application.service.auth.AuthenticationException;
import com.br.nfse.application.service.auth.InternalAuthService;
import com.br.nfse.domain.entity.AuthUser;
import com.br.nfse.domain.entity.UserBase;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Validated
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class AuthController {

    private final InternalAuthService authService;

    public AuthController(InternalAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        InternalAuthService.LoginResult result = authService.authenticate(request.username(), request.password());
        UserSessionView sessionUser = mapUser(result.user(), result.roles());
        return ResponseEntity.ok(new LoginResponse(
            result.accessToken(),
            "Bearer",
            result.expiresAt(),
            result.sessionId(),
            result.sessionToken(),
            result.sessionExpiresAt(),
            
            sessionUser
        ));
    }

    @GetMapping("/session")
    public ResponseEntity<SessionResponse> session(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null) {
            throw new AuthenticationException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Token de autenticaÃ§Ã£o invÃ¡lido ou expirado");
        }
        String sessionId = jwt.getClaimAsString("session_id");
        UserSessionView sessionUser = mapUser(jwt);
        return ResponseEntity.ok(new SessionResponse(sessionId, sessionUser));
    }

    private UserSessionView mapUser(AuthUser user, List<String> roles) {
        List<UserBase> assignments = user.getActiveBaseLinks();
        List<UserSessionView.BaseAccessView> empreendimento = assignments.stream()
            .filter(link -> link.getBase() != null && Boolean.TRUE.equals(link.getBase().getAtivo()))
            .map(this::mapBaseAccess)
            .toList();
        return new UserSessionView(
            user.getId().toString(),
            user.getUsername(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getStatus().getDatabaseValue(),
            roles,
            empreendimento
        );
    }

    private UserSessionView mapUser(Jwt jwt) {
        List<String> roles = Optional.ofNullable(jwt.getClaimAsStringList("perfil")).orElse(List.of());
        List<UserSessionView.BaseAccessView> empreendimento = parseBaseClaims(jwt.getClaims().get("empreendimento"));
        return new UserSessionView(
            jwt.getSubject(),
            jwt.getClaimAsString("username"),
            defaultString(jwt.getClaimAsString("full_name")),
            defaultString(jwt.getClaimAsString("email")),
            defaultString(jwt.getClaimAsString("telefone")),
            defaultString(jwt.getClaimAsString("usuario_status")),
            roles,
            empreendimento
        );
    }

    private List<UserSessionView.BaseAccessView> parseBaseClaims(Object empreendimentoClaim) {
        if (!(empreendimentoClaim instanceof List<?> rawList)) {
            return List.of();
        }
        List<UserSessionView.BaseAccessView> empreendimento = new ArrayList<>();
        for (Object element : rawList) {
            if (!(element instanceof Map<?, ?> map)) {
                continue;
            }
            String id = toString(map.get("id"));
            String identification = toString(map.get("identificacao"));
            String tradeName = toString(map.get("nomeFantasia"));
            boolean primary = toBoolean(map.get("principal"));
            empreendimento.add(new UserSessionView.BaseAccessView(id, identification, tradeName, primary));
        }
        return empreendimento;
    }

    private UserSessionView.BaseAccessView mapBaseAccess(UserBase assignment) {
        return new UserSessionView.BaseAccessView(
            assignment.getBase().getId().toString(),
            defaultString(assignment.getBase().getIdentificacao()),
            defaultString(assignment.getBase().getNomeFantasia()),
            assignment.isPrimaryAssignment()
        );
    }

    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    private String toString(Object value) {
        return value == null ? "" : Objects.toString(value);
    }

    private boolean toBoolean(Object value) {
        if (value instanceof Boolean booleanValue) {
            return booleanValue;
        }
        if (value instanceof String stringValue) {
            return Boolean.parseBoolean(stringValue);
        }
        return false;
    }
}

