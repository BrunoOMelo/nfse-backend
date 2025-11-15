package com.br.nfse.infrastructure.health;

import com.br.nfse.domain.entity.UserStatus;
import com.br.nfse.domain.repository.AuthUserRepository;
import com.br.nfse.domain.repository.UserBaseRepository;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class AdminHealthIndicator implements HealthIndicator {

    private final AuthUserRepository authUserRepository;
    private final UserBaseRepository userBaseRepository;

    public AdminHealthIndicator(AuthUserRepository authUserRepository, UserBaseRepository userBaseRepository) {
        this.authUserRepository = authUserRepository;
        this.userBaseRepository = userBaseRepository;
    }

    @Override
    public Health health() {
        long totalUsers = authUserRepository.count();
        long activeUsers = authUserRepository.countByStatus(UserStatus.ACTIVE);
        long activeAssignments = userBaseRepository.countByEndAtIsNull();
        Health.Builder builder = totalUsers == 0 ? Health.down() : Health.up();
        return builder
            .withDetail("adminUsers", totalUsers)
            .withDetail("activeAdminUsers", activeUsers)
            .withDetail("activeUserBaseLinks", activeAssignments)
            .build();
    }
}
