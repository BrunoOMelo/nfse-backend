package com.br.nfse.application.controller.admin.dto;

import com.br.nfse.domain.entity.TipoBase;
import java.time.LocalDateTime;
import java.util.UUID;

public record AdminBaseResponse(
    UUID id,
    String identification,
    String cnpj,
    String companyName,
    String tradeName,
    TipoBase type,
    Boolean active,
    String state,
    String city,
    String responsibleName,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    long activeUsers
) {
}
