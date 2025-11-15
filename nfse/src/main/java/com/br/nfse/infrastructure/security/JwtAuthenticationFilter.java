package com.br.nfse.infrastructure.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String SESSION_KEY = "session_id";
    private static final String TENANT_KEY = "tenant_id";
    private static final String USER_KEY = "usuario_id";

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
                Jwt jwt = jwtAuthenticationToken.getToken();
                putIfPresent(SESSION_KEY, jwt.getClaimAsString("session_id"));
                putIfPresent(TENANT_KEY, resolveTenant(jwt));
                putIfPresent(USER_KEY, jwt.getClaimAsString("sub"));
            }
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(SESSION_KEY);
            MDC.remove(TENANT_KEY);
            MDC.remove(USER_KEY);
        }
    }

    private void putIfPresent(String key, String value) {
        if (StringUtils.hasText(value)) {
            MDC.put(key, value);
        }
    }

    private String resolveTenant(Jwt jwt) {
        String tenant = jwt.getClaimAsString("id_empreendimento");
        if (StringUtils.hasText(tenant)) {
            return tenant;
        }
        return jwt.getClaimAsString("empreendimento_ativo");
    }
}

