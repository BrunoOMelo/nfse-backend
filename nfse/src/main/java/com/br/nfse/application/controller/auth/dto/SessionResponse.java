package com.br.nfse.application.controller.auth.dto;

public record SessionResponse(
    String sessionId,
    UserSessionView user
) {
}
