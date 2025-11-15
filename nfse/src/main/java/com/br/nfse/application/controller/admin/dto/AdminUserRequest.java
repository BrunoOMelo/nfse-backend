package com.br.nfse.application.controller.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public record AdminUserRequest(
    @NotBlank String username,
    @NotBlank String fullName,
    @Email @NotBlank String email,
    String phone,
    @NotEmpty List<String> roles,
    @NotEmpty List<UUID> baseIds,
    UUID primaryBaseId,
    String temporaryPassword
) {
}
