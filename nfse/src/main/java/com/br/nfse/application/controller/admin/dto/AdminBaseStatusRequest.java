package com.br.nfse.application.controller.admin.dto;

import jakarta.validation.constraints.NotNull;

public record AdminBaseStatusRequest(@NotNull Boolean active) {
}
