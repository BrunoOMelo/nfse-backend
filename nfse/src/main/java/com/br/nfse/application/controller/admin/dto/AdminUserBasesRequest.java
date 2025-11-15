package com.br.nfse.application.controller.admin.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record AdminUserBasesRequest(
    @NotNull List<UUID> baseIds,
    UUID primaryBaseId
) {
}

