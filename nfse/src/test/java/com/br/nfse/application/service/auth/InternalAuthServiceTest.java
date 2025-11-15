package com.br.nfse.application.service.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.br.nfse.domain.entity.AuthUser;
import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.entity.UserBase;
import com.br.nfse.domain.entity.UserStatus;
import com.br.nfse.domain.repository.AuthUserRepository;
import com.br.nfse.infrastructure.security.InternalAuthProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@ExtendWith(MockitoExtension.class)
class InternalAuthServiceTest {

    @Mock
    private AuthUserRepository authUserRepository;

    @Mock
    private SessionTokenService sessionTokenService;

    private InternalAuthService internalAuthService;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        String secret = "test-secret-key-change-1234567890";
        SecretKey secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtEncoder jwtEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(secretKey.getEncoded()));
        InternalAuthProperties properties = new InternalAuthProperties(
            new InternalAuthProperties.JwtProperties(secret, "nfse-backend", 30),
            new InternalAuthProperties.SessionProperties(30)
        );
        internalAuthService = new InternalAuthService(
            authUserRepository,
            passwordEncoder,
            jwtEncoder,
            properties,
            sessionTokenService,
            Clock.fixed(Instant.parse("2025-01-01T00:00:00Z"), ZoneOffset.UTC)
        );
    }

    @Test
    void authenticateShouldReturnTokenWhenCredentialsAreValid() {
        UUID baseId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        AuthUser user = buildUser("admin", "ADMIN", baseId);
        when(authUserRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(authUserRepository.save(any(AuthUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(sessionTokenService.issueSession(eq(user), eq(baseId))).thenReturn(new SessionTokenService.IssuedSession(
            UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
            "session-token",
            Instant.parse("2025-01-01T01:00:00Z"),
            baseId
        ));

        InternalAuthService.LoginResult result = internalAuthService.authenticate("admin", "Admin#123");

        assertNotNull(result);
        assertNotNull(result.accessToken());
        assertEquals("admin", result.user().getUsername());
        assertEquals("Admin User", result.user().getFullName());
    }

    @Test
    void authenticateShouldRejectInvalidPassword() {
        UUID baseId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        AuthUser user = buildUser("admin", "ADMIN", baseId);
        when(authUserRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        assertThrows(AuthenticationException.class, () -> internalAuthService.authenticate("admin", "wrong"));
    }

    private AuthUser buildUser(String username, String roles, UUID baseId) {
        AuthUser user = new AuthUser();
        user.setId(UUID.randomUUID());
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode("Admin#123"));
        user.setRoles(roles);
        user.setFullName("Admin User");
        user.setEmail(username + "@nfse.local");
        user.setPhone("11999999999");
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(Instant.now());

        Base base = new Base();
        base.setId(baseId);
        base.setIdentificacao("Base Teste");
        base.setNomeFantasia("Base Fantasia");
        base.setAtivo(true);

        UserBase assignment = new UserBase();
        assignment.setUser(user);
        assignment.setBase(base);
        assignment.setPrimaryAssignment(true);
        assignment.setStartAt(Instant.parse("2024-12-31T00:00:00Z"));
        assignment.setCreatedAt(Instant.parse("2024-12-31T00:00:00Z"));
        assignment.setUpdatedAt(Instant.parse("2024-12-31T00:00:00Z"));

        user.setBaseLinks(List.of(assignment));
        return user;
    }
}
