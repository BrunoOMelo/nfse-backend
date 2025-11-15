package com.br.nfse.application.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class TenantContextFilter extends OncePerRequestFilter {

    private static final String LEGACY_HEADER = "X-Empreendimento-Id";

    private final TenantAuthenticationExtractor tenantAuthenticationExtractor;

    public TenantContextFilter(TenantAuthenticationExtractor tenantAuthenticationExtractor) {
        this.tenantAuthenticationExtractor = tenantAuthenticationExtractor;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        try {
            Optional<UUID> tenantId = resolveTenantId(request);
            if (tenantId.isPresent()) {
                TenantContext.setTenant(tenantId.get());
            } else if (requiresTenant(request)) {
                respondForbidden(response);
                return;
            }
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private Optional<UUID> resolveTenantId(HttpServletRequest request) {
        String headerValue = request.getHeader(LEGACY_HEADER);
        Optional<UUID> authenticationTenant = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
            .flatMap(authentication -> extractFromAuthentication(authentication, headerValue));
        if (authenticationTenant.isPresent()) {
            return authenticationTenant;
        }
        return parseHeader(headerValue);
    }

    private Optional<UUID> extractFromAuthentication(Authentication authentication, String headerValue) {
        if (authentication == null) {
            return Optional.empty();
        }
        return tenantAuthenticationExtractor.extractTenantId(authentication, headerValue);
    }

    private Optional<UUID> parseHeader(String headerValue) {
        if (headerValue == null) {
            return Optional.empty();
        }
        try {
            String sanitized = headerValue.trim();
            if (sanitized.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(UUID.fromString(sanitized));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private boolean requiresTenant(HttpServletRequest request) {
        if (shouldBypass(request)) {
            return false;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken token)) {
            return false;
        }
        return token.isAuthenticated();
    }

    private boolean shouldBypass(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path == null) {
            return false;
        }
        return path.startsWith("/auth/") || path.startsWith("/actuator/") || path.startsWith("/integration/focus/webhook");
    }

    private void respondForbidden(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        byte[] payload = "{\"mensagem\":\"Empreendimento nÃ£o selecionado para a requisiÃ§Ã£o\"}"
            .getBytes(StandardCharsets.UTF_8);
        response.getOutputStream().write(payload);
    }
}
