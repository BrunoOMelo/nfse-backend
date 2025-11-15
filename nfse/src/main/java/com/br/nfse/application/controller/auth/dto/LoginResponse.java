package com.br.nfse.application.controller.auth.dto;

import java.time.Instant;

public record LoginResponse(
    String accessToken,
    String tokenType,
    Instant expiresAt,
    String sessionId,
    String sessionToken,
    Instant sessionExpiresAt,
    UserSessionView user
) {
}
