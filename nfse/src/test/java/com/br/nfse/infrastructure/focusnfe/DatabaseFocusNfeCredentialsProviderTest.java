package com.br.nfse.infrastructure.focusnfe;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.br.nfse.domain.entity.Base;
import com.br.nfse.domain.repository.BaseRepository;
import com.br.nfse.infrastructure.focusnfe.exception.FocusCredentialsNotConfiguredException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DatabaseFocusNfeCredentialsProviderTest {

    private final BaseRepository repository = mock(BaseRepository.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DatabaseFocusNfeCredentialsProvider provider =
        new DatabaseFocusNfeCredentialsProvider(repository, objectMapper);

    @Test
    void shouldLoadCredentialsFromJsonConfiguration() {
        UUID tenantId = UUID.randomUUID();
        Base base = new Base();
        base.setId(tenantId);
        base.setConfiguracoesFiscais("""
            {
              "focus_nfe": {
                "authentication": "Bearer example",
                "token": "token-value",
                "webhookAuthorization": "secret"
              }
            }
            """);
        when(repository.findById(tenantId)).thenReturn(Optional.of(base));

        FocusNfeCredentials credentials = provider.getFor(tenantId);

        assertThat(credentials.authentication()).isEqualTo("Bearer example");
        assertThat(credentials.token()).isEqualTo("token-value");
        assertThat(credentials.optionalWebhookAuthorization()).contains("secret");
    }

    @Test
    void shouldFailWhenConfigurationIsMissing() {
        UUID tenantId = UUID.randomUUID();
        Base base = new Base();
        base.setId(tenantId);
        base.setConfiguracoesFiscais("{}");
        when(repository.findById(tenantId)).thenReturn(Optional.of(base));

        assertThatThrownBy(() -> provider.getFor(tenantId))
            .isInstanceOf(FocusCredentialsNotConfiguredException.class);
    }
}
