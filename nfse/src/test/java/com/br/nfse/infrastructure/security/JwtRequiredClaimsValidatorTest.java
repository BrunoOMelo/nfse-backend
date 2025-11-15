package com.br.nfse.infrastructure.security;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtRequiredClaimsValidatorTest {

    @Test
    void shouldValidateTokenWithRequiredClaims() {
        JwtRequiredClaimsValidator validator = new JwtRequiredClaimsValidator(List.of("id_empreendimento", "perfil", "session_id"));
        Jwt jwt = Jwt.withTokenValue("token")
            .header("alg", "none")
            .claim("id_empreendimento", "123e4567-e89b-12d3-a456-426614174000")
            .claim("perfil", List.of("MASTER"))
            .claim("session_id", "sessao-123")
            .build();

        OAuth2TokenValidatorResult result = validator.validate(jwt);

        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void shouldFailWhenSessionIdMissing() {
        JwtRequiredClaimsValidator validator = new JwtRequiredClaimsValidator(List.of("id_empreendimento", "perfil", "session_id"));
        Jwt jwt = Jwt.withTokenValue("token")
            .header("alg", "none")
            .claim("id_empreendimento", "123e4567-e89b-12d3-a456-426614174000")
            .claim("perfil", List.of("MASTER"))
            .build();

        OAuth2TokenValidatorResult result = validator.validate(jwt);

        assertFalse(result.getErrors().isEmpty());
    }
}

