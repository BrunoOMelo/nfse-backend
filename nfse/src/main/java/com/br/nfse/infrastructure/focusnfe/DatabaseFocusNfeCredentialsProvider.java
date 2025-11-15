package com.br.nfse.infrastructure.focusnfe;

import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.repository.BaseRepository;
import com.br.nfse.infrastructure.focusnfe.exception.FocusCredentialsNotConfiguredException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class DatabaseFocusNfeCredentialsProvider implements FocusNfeCredentialsProvider {

    private static final String ROOT_NODE = "focus_nfe";
    private static final String AUTHENTICATION_NODE = "authentication";
    private static final String TOKEN_NODE = "token";
    private static final String WEBHOOK_NODE = "webhookAuthorization";

    private final BaseRepository baseRepository;
    private final ObjectMapper objectMapper;

    public DatabaseFocusNfeCredentialsProvider(
        BaseRepository baseRepository,
        ObjectMapper objectMapper
    ) {
        this.baseRepository = baseRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public FocusNfeCredentials getFor(UUID idEmpreendimento) {
        Base base = baseRepository.findById(idEmpreendimento)
            .orElseThrow(() -> new FocusCredentialsNotConfiguredException(
                "Base nao encontrada para carregar credenciais FocusNFe"));

        String configuracoesFiscais = base.getConfiguracoesFiscais();
        if (!StringUtils.hasText(configuracoesFiscais)) {
            throw new FocusCredentialsNotConfiguredException(
                "Credenciais da FocusNFe nao configuradas para a base");
        }

        JsonNode rootNode = readConfiguracoes(configuracoesFiscais);
        JsonNode focusNode = rootNode.path(ROOT_NODE);
        if (focusNode.isMissingNode() || focusNode.isNull()) {
            throw new FocusCredentialsNotConfiguredException(
                "Configuracoes da FocusNFe ausentes no JSON da base");
        }

        String authentication = readOptionalText(focusNode, AUTHENTICATION_NODE);
        String token = readOptionalText(focusNode, TOKEN_NODE);
        String webhookAuthorization = readOptionalText(focusNode, WEBHOOK_NODE);

        return new FocusNfeCredentials(authentication, token, webhookAuthorization);
    }

    private JsonNode readConfiguracoes(String configuracoesFiscais) {
        try {
            return objectMapper.readTree(configuracoesFiscais);
        } catch (Exception exception) {
            throw new FocusCredentialsNotConfiguredException(
                "Configuracoes fiscais da base estao em formato invalido", exception);
        }
    }

    private String readOptionalText(JsonNode node, String fieldName) {
        JsonNode field = node.path(fieldName);
        if (field.isMissingNode() || field.isNull()) {
            return null;
        }
        String value = field.asText();
        return value.isBlank() ? null : value;
    }
}
