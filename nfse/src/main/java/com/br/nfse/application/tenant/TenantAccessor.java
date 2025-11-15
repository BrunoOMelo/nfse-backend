package com.br.nfse.application.tenant;

import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class TenantAccessor {

    public UUID requireCurrentTenant() {
        return TenantContext.getTenant()
            .orElseThrow(() -> new TenantNotResolvedException("Empreendimento nao resolvido para a requisicao atual"));
    }
}
