package com.br.nfse.infrastructure.focusnfe;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Component
@Validated
@ConfigurationProperties(prefix = "focus.nfe")
public class FocusNfeProperties {
	@NotBlank
	private String baseUrl;
	private String token;
	private String authentication;
	private String webhookAuthorization;
	@NotNull
	private Integer timeoutMs;

	public String getBaseUrl() {
		return baseUrl;
	}
	public void setBaseUrl(String baseUrl) {
		this.baseUrl = baseUrl;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getAuthentication() {
		return authentication;
	}
	public void setAuthentication(String authentication) {
		this.authentication = authentication;
	}
	public Integer getTimeoutMs() {
		return timeoutMs;
	}
	public void setTimeoutMs(Integer timeoutMs) {
		this.timeoutMs = timeoutMs;
	}
	public String getWebhookAuthorization() {
		return webhookAuthorization;
	}
	public void setWebhookAuthorization(String webhookAuthorization) {
		this.webhookAuthorization = webhookAuthorization;
	}
}
