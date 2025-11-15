package com.br.nfse.infrastructure.persistence;

import com.br.nfse.application.tenant.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10)
public class TenantHibernateFilter extends OncePerRequestFilter {

    private static final String FILTER_NAME = "tenantFilter";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        Session session = entityManager.unwrap(Session.class);
        Optional<UUID> tenantId = TenantContext.getTenant();
        boolean enabled = false;
        if (tenantId.isPresent()) {
            Filter filter = session.enableFilter(FILTER_NAME);
            filter.setParameter("tenantId", tenantId.get());
            enabled = true;
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            if (enabled) {
                session.disableFilter(FILTER_NAME);
            }
        }
    }
}
