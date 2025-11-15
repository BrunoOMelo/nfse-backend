package com.br.nfse.application.tenant;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TenantContextFilterTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldBlockAuthenticatedRequestWithoutTenant() throws ServletException, IOException {
        TenantAuthenticationExtractor extractor = (authentication, tenantHeader) -> Optional.empty();
        TenantContextFilter filter = new TenantContextFilter(extractor);

        Jwt jwt = Jwt.withTokenValue("token")
            .header("alg", "none")
            .claim("perfil", Collections.singletonList("MASTER"))
            .claim("session_id", "sessao-123")
            .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, Collections.emptyList(), "user"));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/empreendimento");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(403, response.getStatus());
    }

    @Test
    void shouldPropagateTenantWhenResolved() throws ServletException, IOException {
        UUID tenantId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        TenantAuthenticationExtractor extractor = (authentication, tenantHeader) -> Optional.of(tenantId);
        TenantContextFilter filter = new TenantContextFilter(extractor);

        Jwt jwt = Jwt.withTokenValue("token")
            .header("alg", "none")
            .claim("perfil", Collections.singletonList("MASTER"))
            .claim("session_id", "sessao-123")
            .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, Collections.emptyList(), "user"));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/empreendimento");
        MockHttpServletResponse response = new MockHttpServletResponse();

        CapturingFilterChain chain = new CapturingFilterChain();
        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertTrue(chain.wasTenantAvailable());
    }

    private static class CapturingFilterChain extends MockFilterChain {

        private boolean tenantAvailable;

        @Override
        public void doFilter(ServletRequest request, ServletResponse response) throws IOException, ServletException {
            tenantAvailable = TenantContext.getTenant().isPresent();
            super.doFilter(request, response);
        }

        private boolean wasTenantAvailable() {
            return tenantAvailable;
        }
    }
}

