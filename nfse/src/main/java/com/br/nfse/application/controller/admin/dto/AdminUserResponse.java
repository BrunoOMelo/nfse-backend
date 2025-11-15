package com.br.nfse.application.controller.admin.dto;

import com.br.nfse.domain.entity.UserStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AdminUserResponse(
    UUID id,
    String username,
    String fullName,
    String email,
    String phone,
    UserStatus status,
    List<String> roles,
    Instant createdAt,
    Instant lastLoginAt,
    Instant passwordUpdatedAt,
    List<AdminUserBaseView> empreendimento,
    int baseCount,
    String temporaryPassword
) {
}

