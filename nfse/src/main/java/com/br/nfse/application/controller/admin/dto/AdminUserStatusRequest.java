package com.br.nfse.application.controller.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminUserStatusRequest(
    @NotBlank String status
) {
}
