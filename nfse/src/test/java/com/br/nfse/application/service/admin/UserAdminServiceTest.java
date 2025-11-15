package com.br.nfse.application.service.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.br.nfse.application.controller.admin.dto.AdminUserRequest;
import com.br.nfse.application.controller.admin.dto.AdminUserStatusRequest;
import com.br.nfse.application.controller.admin.dto.AdminUserResponse;
import com.br.nfse.domain.entity.AuthUser;
import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.entity.TipoBase;
import com.br.nfse.domain.entity.UserBase;
import com.br.nfse.domain.entity.UserStatus;
import com.br.nfse.domain.repository.AuthUserRepository;
import com.br.nfse.domain.repository.BaseRepository;
import com.br.nfse.application.service.auth.SessionTokenService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserAdminServiceTest {

    @Mock
    private AuthUserRepository authUserRepository;

    @Mock
    private BaseRepository baseRepository;

    @Mock
    private SessionTokenService sessionTokenService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserAdminService userAdminService;

    private final Clock fixedClock = Clock.fixed(Instant.parse("2025-01-01T12:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        userAdminService = new UserAdminService(
            authUserRepository,
            baseRepository,
            sessionTokenService,
            passwordEncoder,
            fixedClock,
            new java.security.SecureRandom()
        );
    }

    @Test
    void shouldCreateUserWithTemporaryPassword() {
        UUID baseId = UUID.randomUUID();
        Base base = buildBase(baseId, true);
        AdminUserRequest request = new AdminUserRequest(
            "admin",
            "Administrador Teste",
            "admin@nfse.local",
            "11999990000",
            List.of("admin"),
            List.of(baseId),
            baseId,
            "S3nh@Temp!"
        );

        when(authUserRepository.existsByUsernameIgnoreCase("admin")).thenReturn(false);
        when(authUserRepository.existsByEmail("admin@nfse.local")).thenReturn(false);
        when(baseRepository.findAllById(any())).thenReturn(List.of(base));
        when(passwordEncoder.encode("S3nh@Temp!")).thenReturn("hashed");
        when(authUserRepository.save(any(AuthUser.class))).thenAnswer(invocation -> {
            AuthUser entity = invocation.getArgument(0);
            entity.setId(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"));
            return entity;
        });

        AdminUserResponse response = userAdminService.create(request);

        assertEquals("admin", response.username());
        assertEquals("Administrador Teste", response.fullName());
        assertEquals(1, response.baseCount());
        assertEquals("S3nh@Temp!", response.temporaryPassword());

        ArgumentCaptor<AuthUser> captor = ArgumentCaptor.forClass(AuthUser.class);
        verify(authUserRepository).save(captor.capture());
        AuthUser saved = captor.getValue();
        assertThat(saved.getBaseLinks()).hasSize(1);
        assertThat(saved.getBaseLinks().get(0).isPrimaryAssignment()).isTrue();
    }

    @Test
    void shouldRevokeSessionsWhenInactivatingUser() {
        UUID userId = UUID.randomUUID();
        AuthUser user = buildUser(userId, "ADMIN");
        when(authUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(authUserRepository.save(user)).thenReturn(user);
        when(sessionTokenService.revokeActiveSessions(userId)).thenReturn(2);

        AdminUserResponse response = userAdminService.updateStatus(userId, new AdminUserStatusRequest("INATIVO"));

        assertEquals(UserStatus.INACTIVE, response.status());
        verify(sessionTokenService).revokeActiveSessions(userId);
    }

    private Base buildBase(UUID baseId, boolean active) {
        Base base = new Base();
        base.setId(baseId);
        base.setIdentificacao("Base Alpha");
        base.setNomeFantasia("Alpha");
        base.setTipoBase(TipoBase.CENTRO_OPERACIONAL);
        base.setAtivo(active);
        base.setUf("SP");
        base.setMunicipio("Sao Paulo");
        return base;
    }

    private AuthUser buildUser(UUID id, String roles) {
        AuthUser user = new AuthUser();
        user.setId(id);
        user.setUsername("admin");
        user.setFullName("Administrador");
        user.setEmail("admin@nfse.local");
        user.setRoles(roles);
        user.setStatus(UserStatus.ACTIVE);
        user.setPasswordHash("hashed");

        Base base = buildBase(UUID.randomUUID(), true);
        UserBase link = new UserBase();
        link.setUser(user);
        link.setBase(base);
        link.setPrimaryAssignment(true);
        user.setBaseLinks(List.of(link));
        return user;
    }
}
