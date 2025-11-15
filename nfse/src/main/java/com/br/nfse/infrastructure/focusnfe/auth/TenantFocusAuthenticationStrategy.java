package com.br.nfse.infrastructure.focusnfe.auth;

import com.br.nfse.application.tenant.TenantAccessor;
import com.br.nfse.infrastructure.focusnfe.FocusNfeCredentials;
import com.br.nfse.infrastructure.focusnfe.FocusNfeCredentialsProvider;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class TenantFocusAuthenticationStrategy implements FocusAuthenticationStrategy {

    private final TenantAccessor tenantAccessor;
    private final FocusNfeCredentialsProvider credentialsProvider;

    public TenantFocusAuthenticationStrategy(
        TenantAccessor tenantAccessor,
        FocusNfeCredentialsProvider credentialsProvider
    ) {
        this.tenantAccessor = tenantAccessor;
        this.credentialsProvider = credentialsProvider;
    }

    @Override
    public String headerValue() {
        UUID idEmpreendimento = tenantAccessor.requireCurrentTenant();
        FocusNfeCredentials credentials = credentialsProvider.getFor(idEmpreendimento);
        return credentials.authorizationHeader();
    }
}
