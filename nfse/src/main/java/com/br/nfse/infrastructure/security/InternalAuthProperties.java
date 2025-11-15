package com.br.nfse.infrastructure.security;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "internal-auth")
public record InternalAuthProperties(
    @NotNull JwtProperties jwt,
    @NotNull SessionProperties session
) {

    public record JwtProperties(
        @NotBlank String secret,
        @NotBlank String issuer,
        @Min(5) long expirationMinutes
    ) {
    }

    public record SessionProperties(
        @Min(5) long expirationMinutes
    ) {
    }
}
