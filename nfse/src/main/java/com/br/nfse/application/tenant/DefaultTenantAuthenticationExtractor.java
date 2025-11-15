package com.br.nfse.application.tenant;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class DefaultTenantAuthenticationExtractor implements TenantAuthenticationExtractor {

    @Override
    public Optional<UUID> extractTenantId(Authentication authentication, String tenantHeader) {
        if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            return extractFromJwt(jwtAuthenticationToken.getToken(), tenantHeader);
        }
        return Optional.empty();
    }

    private Optional<UUID> extractFromJwt(Jwt jwt, String tenantHeader) {
        Optional<UUID> directClaim = readUuidClaim(jwt, "id_empreendimento");
        if (directClaim.isPresent()) {
            return directClaim;
        }
        Optional<UUID> selectedClaim = readUuidClaim(jwt, "empreendimento_ativo");
        if (selectedClaim.isPresent()) {
            return selectedClaim;
        }
        Set<UUID> empreendimento = readUuidCollection(jwt, "empreendimento");
        if (empreendimento.isEmpty()) {
            return Optional.empty();
        }
        Optional<UUID> headerTenant = parseUuid(tenantHeader);
        if (headerTenant.filter(empreendimento::contains).isPresent()) {
            return headerTenant;
        }
        if (empreendimento.size() == 1) {
            return empreendimento.stream().findFirst();
        }
        return Optional.empty();
    }

    private Optional<UUID> readUuidClaim(Jwt jwt, String claimName) {
        Object claimValue = jwt.getClaims().get(claimName);
        if (claimValue instanceof UUID uuidValue) {
            return Optional.of(uuidValue);
        }
        if (claimValue instanceof String stringValue) {
            return parseUuid(stringValue);
        }
        return Optional.empty();
    }

    private Set<UUID> readUuidCollection(Jwt jwt, String claimName) {
        Object claimValue = jwt.getClaims().get(claimName);
        if (!(claimValue instanceof Collection<?> collectionValue)) {
            return Set.of();
        }
        Set<UUID> resolved = new LinkedHashSet<>();
        for (Object element : collectionValue) {
            if (Objects.isNull(element)) {
                continue;
            }
            parseUuid(element.toString()).ifPresent(resolved::add);
        }
        return resolved;
    }

    private Optional<UUID> parseUuid(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}

