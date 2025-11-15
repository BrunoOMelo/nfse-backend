package com.br.nfse.infrastructure.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CteMetricsRecorder {

    private final MeterRegistry meterRegistry;

    public CteMetricsRecorder(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void recordSuccess(String statusSefaz) {
        meterRegistry.counter("cte_ingest_total", List.of(Tag.of("status", normalize(statusSefaz)))).increment();
    }

    public void recordFailure(String reason) {
        meterRegistry.counter("cte_ingest_failures_total", List.of(Tag.of("reason", normalize(reason)))).increment();
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "UNKNOWN";
        }
        return value.trim().toUpperCase();
    }
}
