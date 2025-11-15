package com.br.nfse.application.controller.admin.dto;

import java.util.UUID;

public record AdminUserBaseView(
    UUID id,
    String identification,
    String tradeName,
    boolean active,
    boolean primary
) {
}
