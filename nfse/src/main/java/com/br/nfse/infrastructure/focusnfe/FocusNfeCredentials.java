package com.br.nfse.infrastructure.focusnfe;

import java.util.Optional;
import org.springframework.util.StringUtils;

public record FocusNfeCredentials(
    String authentication,
    String token,
    String webhookAuthorization
) {

    public String authorizationHeader() {
        if (StringUtils.hasText(authentication)) {
            return authentication;
        }
        if (StringUtils.hasText(token)) {
            return "Bearer " + token;
        }
        throw new IllegalStateException("Credenciais da FocusNFe ausentes para o empreendimento");
    }

    public Optional<String> optionalWebhookAuthorization() {
        return Optional.ofNullable(webhookAuthorization).filter(StringUtils::hasText);
    }
}
