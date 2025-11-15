package com.br.nfse.application.tenant;

import java.util.Optional;
import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<UUID> currentTenant = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenant(UUID tenantId) {
        currentTenant.set(tenantId);
    }

    public static Optional<UUID> getTenant() {
        return Optional.ofNullable(currentTenant.get());
    }

    public static void clear() {
        currentTenant.remove();
    }
}
