package com.br.nfse.application.tenant;

import java.util.Optional;
import java.util.UUID;
import org.springframework.security.core.Authentication;

public interface TenantAuthenticationExtractor {

    Optional<UUID> extractTenantId(Authentication authentication, String tenantHeader);
}
