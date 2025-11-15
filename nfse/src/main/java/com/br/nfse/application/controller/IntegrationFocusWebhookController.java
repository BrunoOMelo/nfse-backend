package com.br.nfse.application.controller;

import com.br.nfse.infrastructure.focusnfe.FocusNfeProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/integrations/focus/webhook")
@RequiredArgsConstructor
public class IntegrationFocusWebhookController {
    private final FocusNfeProperties props;

    @PostMapping("/{event}")
    public ResponseEntity<String> receive(@PathVariable String event,
                                          @RequestHeader(name = "Authorization", required = false) String authorization,
                                          @RequestBody(required = false) String body) {
        String expected = props.getWebhookAuthorization() != null ? props.getWebhookAuthorization() : System.getenv("FOCUS_AUTHORIZATION");
        if (authorization == null || expected == null || !authorization.equals(expected)) {
            return ResponseEntity.status(401).body("Acesso nÃ£o autorizado: credenciais do webhook invÃ¡lidas");
        }
        return ResponseEntity.ok("Recebido");
    }
}
