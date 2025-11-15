package com.br.nfse.infrastructure.focusnfe;

import java.util.UUID;

public interface FocusNfeCredentialsProvider {

    FocusNfeCredentials getFor(UUID idEmpreendimento);
}
