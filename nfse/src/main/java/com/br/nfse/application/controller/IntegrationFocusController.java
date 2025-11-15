package com.br.nfse.application.controller;

import com.br.nfse.application.dto.integration.focusnfe.CteIssueRequest;
import com.br.nfse.application.service.FocusNfeIntegrationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/integrations/focus")
@RequiredArgsConstructor
public class IntegrationFocusController {
	private final FocusNfeIntegrationService service;

    @PostMapping(value = "/cte", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> issue(@Valid @RequestBody CteIssueRequest req) {
        return ResponseEntity.ok(service.issueCte(req.getReference(), req.getPayload()));
    }

    @GetMapping("/cte/{ref}")
    public ResponseEntity<String> get(@PathVariable String ref, @RequestParam(name = "completa", required = false, defaultValue = "0") int completa) {
        return ResponseEntity.ok(completa == 1 ? service.getCte(ref, true) : service.getCte(ref));
    }

    @GetMapping(value = "/cte/{ref}/xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<byte[]> xml(@PathVariable String ref, @RequestParam(name = "completa", required = false, defaultValue = "0") int completa) {
        return ResponseEntity.ok(completa == 1 ? service.getCteXml(ref, true) : service.getCteXml(ref));
    }

	@GetMapping(value = "/cte/{ref}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> pdf(@PathVariable String ref) {
		return ResponseEntity.ok(service.getCtePdf(ref));
	}

    @PostMapping(value = "/cte/{ref}/cancel", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> cancel(@PathVariable String ref, @RequestBody String payload) {
        return ResponseEntity.ok(service.cancelCte(ref, payload));
    }

    @PostMapping("/hooks")
    public ResponseEntity<String> createHook(@RequestParam @NotBlank String cnpj,
                                           @RequestParam @NotBlank String event,
                                           @RequestParam("url") @NotBlank String callbackUrl) {
        return ResponseEntity.ok(service.createHook(cnpj, event, callbackUrl));
    }

    @GetMapping("/cte/chave/{key}")
    public ResponseEntity<String> byAccessKey(@PathVariable("key") String accessKey) {
        return ResponseEntity.ok(service.getCteByAccessKey(accessKey));
    }

    @PostMapping(value = "/cte/{ref}/email", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> resendEmail(@PathVariable String ref, @RequestBody String payload) {
        return ResponseEntity.ok(service.sendCteEmail(ref, payload));
    }

    @PostMapping(value = "/cte/{ref}/events/{event}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> postEvent(@PathVariable String ref, @PathVariable String event, @RequestBody String payload) {
        return ResponseEntity.ok(service.postCteEvent(ref, event, payload));
    }
}


