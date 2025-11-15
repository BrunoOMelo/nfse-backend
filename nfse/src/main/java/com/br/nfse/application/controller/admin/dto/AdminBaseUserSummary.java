package com.br.nfse.application.controller.admin.dto;

import com.br.nfse.domain.entity.UserStatus;
import java.util.List;
import java.util.UUID;

public record AdminBaseUserSummary(
    UUID id,
    String username,
    String fullName,
    String email,
    List<String> roles,
    UserStatus status,
    boolean primary
) {
}
