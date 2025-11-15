package com.br.nfse.application.controller.auth.dto;

import java.util.List;

public record UserSessionView(
    String id,
    String username,
    String fullName,
    String email,
    String phone,
    String status,
    List<String> roles,
    List<BaseAccessView> empreendimento
) {

    public record BaseAccessView(
        String id,
        String identification,
        String tradeName,
        boolean primary
    ) {
    }
}

