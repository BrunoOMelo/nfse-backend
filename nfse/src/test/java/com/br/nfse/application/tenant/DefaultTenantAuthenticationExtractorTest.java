package com.br.nfse.application.tenant;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class DefaultTenantAuthenticationExtractorTest {

    private final DefaultTenantAuthenticationExtractor extractor = new DefaultTenantAuthenticationExtractor();

    @Test
    void shouldExtractTenantFromDirectClaim() {
        UUID tenantId = UUID.randomUUID();
        Jwt jwt = jwtWithClaims(Map.of("id_empreendimento", tenantId.toString()));
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);

        Optional<UUID> result = extractor.extractTenantId(authentication, null);

        assertThat(result).contains(tenantId);
    }

    @Test
    void shouldExtractTenantFromSelectedClaimWhenPresent() {
        UUID tenantId = UUID.randomUUID();
        Jwt jwt = jwtWithClaims(Map.of("empreendimento_ativo", tenantId.toString()));
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);

        Optional<UUID> result = extractor.extractTenantId(authentication, null);

        assertThat(result).contains(tenantId);
    }

    @Test
    void shouldFallbackToHeaderWhenMultipleTenantsAndHeaderMatches() {
        UUID tenantId = UUID.randomUUID();
        Jwt jwt = jwtWithClaims(Map.of("empreendimento", java.util.List.of(tenantId.toString(), UUID.randomUUID().toString())));
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);

        Optional<UUID> result = extractor.extractTenantId(authentication, tenantId.toString());

        assertThat(result).contains(tenantId);
    }

    @Test
    void shouldReturnEmptyWhenNoTenantInfoAvailable() {
        Jwt jwt = jwtWithClaims(Map.of("sub", UUID.randomUUID().toString()));
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);

        Optional<UUID> result = extractor.extractTenantId(authentication, null);

        assertThat(result).isEmpty();
    }

    private Jwt jwtWithClaims(Map<String, Object> claims) {
        return new Jwt(
            "token",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Map.of("alg", "none"),
            claims
        );
    }
}



