package com.br.nfse.application.controller.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record AdminUserUpdateRequest(
    @NotBlank String fullName,
    @Email @NotBlank String email,
    String phone,
    @NotEmpty List<String> roles
) {
}
