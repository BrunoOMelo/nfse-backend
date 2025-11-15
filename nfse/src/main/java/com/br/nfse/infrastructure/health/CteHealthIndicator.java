package com.br.nfse.infrastructure.health;

import com.br.nfse.domain.repository.CteRepository;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class CteHealthIndicator implements HealthIndicator {

    private final CteRepository cteRepository;

    public CteHealthIndicator(CteRepository cteRepository) {
        this.cteRepository = cteRepository;
    }

    @Override
    public Health health() {
        long emitted = cteRepository.countByStatusSefaz("AUTORIZADO");
        long processing = cteRepository.countByStatusSefaz("PROCESSANDO");
        long failed = cteRepository.countByStatusSefaz("ERRO");
        Health.Builder builder = failed > emitted ? Health.down() : Health.up();
        return builder
            .withDetail("cteEmitted", emitted)
            .withDetail("cteProcessing", processing)
            .withDetail("cteFailed", failed)
            .build();
    }
}
