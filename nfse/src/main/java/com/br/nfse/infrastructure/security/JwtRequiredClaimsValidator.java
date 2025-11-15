package com.br.nfse.infrastructure.security;

import java.util.Collection;
import java.util.List;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.StringUtils;

public class JwtRequiredClaimsValidator implements OAuth2TokenValidator<Jwt> {

    private static final OAuth2Error ERROR = new OAuth2Error(
        "invalid_token",
        "Token de autenticação inválido ou expirado",
        null
    );

    private final List<String> requiredClaims;

    public JwtRequiredClaimsValidator(List<String> requiredClaims) {
        this.requiredClaims = List.copyOf(requiredClaims);
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        for (String claim : requiredClaims) {
            if (!token.hasClaim(claim)) {
                return OAuth2TokenValidatorResult.failure(ERROR);
            }
            Object value = token.getClaims().get(claim);
            if (isEmpty(value, claim)) {
                return OAuth2TokenValidatorResult.failure(ERROR);
            }
        }
        return OAuth2TokenValidatorResult.success();
    }

    private boolean isEmpty(Object value, String claim) {
        if (value == null) {
            return true;
        }
        if (value instanceof String stringValue) {
            return !StringUtils.hasText(stringValue);
        }
        if (value instanceof Collection<?> collection) {
            if (collection.isEmpty()) {
                return true;
            }
            if ("perfil".equals(claim)) {
                return collection.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .map(String::trim)
                    .noneMatch(StringUtils::hasText);
            }
            return false;
        }
        return false;
    }
}


