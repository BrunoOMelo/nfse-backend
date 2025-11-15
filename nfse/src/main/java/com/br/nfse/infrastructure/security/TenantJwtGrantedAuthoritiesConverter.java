package com.br.nfse.infrastructure.security;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

public class TenantJwtGrantedAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final String perfil_CLAIM = "perfil";
    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Object claimValue = jwt.getClaims().get(perfil_CLAIM);
        if (!(claimValue instanceof Collection<?> collection)) {
            return Set.of();
        }
        Set<String> roles = new LinkedHashSet<>();
        for (Object entry : collection) {
            if (Objects.isNull(entry)) {
                continue;
            }
            String normalized = entry.toString().trim();
            if (normalized.isEmpty()) {
                continue;
            }
            roles.add(normalized.toUpperCase(Locale.ROOT));
        }
        return roles.stream()
            .map(role -> role.startsWith(ROLE_PREFIX) ? role : ROLE_PREFIX + role)
            .map(SimpleGrantedAuthority::new)
            .collect(Collectors.toUnmodifiableSet());
    }
}

