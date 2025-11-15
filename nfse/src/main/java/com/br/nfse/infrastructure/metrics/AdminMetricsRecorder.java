package com.br.nfse.infrastructure.metrics;

import com.br.nfse.domain.entity.AuthUser;
import com.br.nfse.domain.entity.Base;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import java.util.Collection;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AdminMetricsRecorder {

    private final MeterRegistry meterRegistry;

    public AdminMetricsRecorder(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void recordUserCreated(AuthUser user, Collection<Base> bases) {
        incrementUserCounter("create", user);
        incrementBaseAssignments("create", bases);
    }

    public void recordUserUpdated(AuthUser user) {
        incrementUserCounter("update", user);
    }

    public void recordUserStatusChange(AuthUser user) {
        incrementUserCounter("status", user);
    }

    public void recordUserBases(AuthUser user, Collection<Base> bases) {
        incrementBaseAssignments("assign", bases);
        incrementUserCounter("bases", user);
    }

    public void recordBaseUpdate(String action, Base base) {
        List<Tag> tags = List.of(
            Tag.of("action", action),
            Tag.of("status", Boolean.TRUE.equals(base.getAtivo()) ? "ATIVO" : "INATIVO"),
            Tag.of("tipo", base.getTipoBase() != null ? base.getTipoBase().name() : "UNKNOWN")
        );
        meterRegistry.counter("admin_base_updates_total", tags).increment();
    }

    private void incrementUserCounter(String action, AuthUser user) {
        List<Tag> tags = List.of(
            Tag.of("action", action),
            Tag.of("status", user.getStatus() != null ? user.getStatus().name() : "UNKNOWN")
        );
        meterRegistry.counter("admin_user_operations_total", tags).increment();
    }

    private void incrementBaseAssignments(String action, Collection<Base> bases) {
        long count = bases == null ? 0 : bases.size();
        meterRegistry.counter("admin_user_base_links_total", "action", action)
            .increment(count == 0 ? 1 : count);
    }
}
