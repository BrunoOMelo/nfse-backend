package com.br.nfse.application.service.auth;

import com.br.nfse.domain.entity.AuthSession;
import com.br.nfse.domain.entity.AuthUser;
import com.br.nfse.domain.repository.AuthSessionRepository;
import com.br.nfse.infrastructure.security.InternalAuthProperties;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionTokenService {

    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder TOKEN_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private final AuthSessionRepository authSessionRepository;
    private final InternalAuthProperties properties;
    private final Clock clock;

    @org.springframework.beans.factory.annotation.Autowired
    public SessionTokenService(
        AuthSessionRepository authSessionRepository,
        InternalAuthProperties properties
    ) {
        this(authSessionRepository, properties, Clock.systemUTC());
    }

    SessionTokenService(
        AuthSessionRepository authSessionRepository,
        InternalAuthProperties properties,
        Clock clock
    ) {
        this.authSessionRepository = authSessionRepository;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public IssuedSession issueSession(AuthUser user, UUID tenantId) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }
        Instant now = clock.instant();
        AuthSession session = new AuthSession();
        session.setId(UUID.randomUUID());
        session.setUserId(user.getId());
        session.setTenantId(tenantId);
        session.setToken(generateToken());
        session.setCreatedAt(now);
        session.setUpdatedAt(now);
        session.setExpiresAt(now.plus(properties.session().expirationMinutes(), ChronoUnit.MINUTES));
        session.setRevokedAt(null);
        AuthSession saved = authSessionRepository.save(session);
        return new IssuedSession(saved.getId(), saved.getToken(), saved.getExpiresAt(), saved.getTenantId());
    }

    @Transactional(readOnly = true)
    public Optional<AuthSession> findActiveSession(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        Instant now = clock.instant();
        return authSessionRepository.findByToken(token)
            .filter(session -> session.getRevokedAt() == null)
            .filter(session -> session.getExpiresAt() != null && !session.getExpiresAt().isBefore(now));
    }

    @Transactional
    public AuthSession revokeSession(AuthSession session) {
        if (session == null) {
            throw new IllegalArgumentException("session must not be null");
        }
        Instant now = clock.instant();
        session.markRevoked(now);
        return authSessionRepository.save(session);
    }

    @Transactional
    public AuthSession switchTenant(AuthSession session, UUID tenantId) {
        if (session == null) {
            throw new IllegalArgumentException("session must not be null");
        }
        Instant now = clock.instant();
        session.updateTenant(tenantId, now);
        return authSessionRepository.save(session);
    }

    @Transactional
    public AuthSession refreshExpiration(AuthSession session) {
        if (session == null) {
            throw new IllegalArgumentException("session must not be null");
        }
        Instant now = clock.instant();
        Instant newExpiration = now.plus(properties.session().expirationMinutes(), ChronoUnit.MINUTES);
        session.refreshExpiration(newExpiration, now);
        return authSessionRepository.save(session);
    }

    @Transactional
    public int revokeActiveSessions(UUID userId) {
        if (userId == null) {
            return 0;
        }
        List<AuthSession> sessions = authSessionRepository.findByUserIdAndRevokedAtIsNull(userId);
        if (sessions.isEmpty()) {
            return 0;
        }
        Instant now = clock.instant();
        sessions.forEach(session -> session.markRevoked(now));
        authSessionRepository.saveAll(sessions);
        return sessions.size();
    }

    private String generateToken() {
        byte[] buffer = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(buffer);
        return TOKEN_ENCODER.encodeToString(buffer);
    }

    public record IssuedSession(UUID id, String token, Instant expiresAt, UUID tenantId) {
    }
}
