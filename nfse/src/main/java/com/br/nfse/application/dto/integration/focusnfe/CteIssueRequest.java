package com.br.nfse.application.dto.integration.focusnfe;

import jakarta.validation.constraints.NotBlank;

public class CteIssueRequest {
	@NotBlank
	private String reference;
	@NotBlank
	private String payload;
	public String getReference() { return reference; }
	public void setReference(String reference) { this.reference = reference; }
	public String getPayload() { return payload; }
	public void setPayload(String payload) { this.payload = payload; }
}


