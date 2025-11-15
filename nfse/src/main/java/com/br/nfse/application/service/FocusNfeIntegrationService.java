package com.br.nfse.application.service;

import com.br.nfse.application.tenant.TenantAccessor;
import com.br.nfse.infrastructure.focusnfe.FocusNfeClient;
import com.br.nfse.infrastructure.focusnfe.FocusNfeCredentials;
import com.br.nfse.infrastructure.focusnfe.FocusNfeCredentialsProvider;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FocusNfeIntegrationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FocusNfeIntegrationService.class);

    private final FocusNfeClient client;
    private final TenantAccessor tenantAccessor;
    private final FocusNfeCredentialsProvider credentialsProvider;

    public String issueCte(String reference, String payload) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("issue-cte", tenantId, reference);
        return client.issueCte(reference, payload);
    }

    public String getCte(String reference) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("get-cte", tenantId, reference);
        return client.getCte(reference);
    }

    public String getCte(String reference, boolean complete) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("get-cte", tenantId, reference);
        return client.getCte(reference, complete);
    }

    public byte[] getCteXml(String reference) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("get-cte-xml", tenantId, reference);
        return client.getCteXml(reference);
    }

    public byte[] getCteXml(String reference, boolean complete) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("get-cte-xml", tenantId, reference);
        return client.getCteXml(reference, complete);
    }

    public byte[] getCtePdf(String reference) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("get-cte-pdf", tenantId, reference);
        return client.getCtePdf(reference);
    }

    public String getCteByAccessKey(String accessKey) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("get-cte-chave", tenantId, accessKey);
        return client.getCteByAccessKey(accessKey);
    }

    public String cancelCte(String reference, String payload) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("cancel-cte", tenantId, reference);
        return client.cancelCte(reference, payload);
    }

    public String sendCteEmail(String reference, String payload) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("send-cte-email", tenantId, reference);
        return client.sendCteEmail(reference, payload);
    }

    public String postCteEvent(String reference, String event, String payload) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        logFocusCall("post-cte-event", tenantId, reference);
        return client.postCteEvent(reference, event, payload);
    }

    public String createHook(String cnpj, String event, String url) {
        UUID tenantId = tenantAccessor.requireCurrentTenant();
        FocusNfeCredentials credentials = credentialsProvider.getFor(tenantId);
        logFocusCall("create-hook", tenantId, event);
        return client.createHook(cnpj, event, url, credentials);
    }

    private void logFocusCall(String operacao, UUID tenantId, String detalhe) {
        if (detalhe == null || detalhe.isBlank()) {
            LOGGER.info("FocusNFe {} executada para tenant_id={}", operacao, tenantId);
            return;
        }
        LOGGER.info("FocusNFe {} executada para tenant_id={} detalhe={}", operacao, tenantId, detalhe);
    }
}
