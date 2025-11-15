package com.br.nfse.infrastructure.focusnfe;

import com.br.nfse.infrastructure.focusnfe.auth.FocusAuthenticationStrategy;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.util.retry.Retry;

@Component
public class FocusNfeClient {

    private final FocusAuthenticationStrategy authenticationStrategy;
    private final WebClient webClient;
    private final Retry retrySpec;

    public FocusNfeClient(
        FocusNfeProperties properties,
        WebClient.Builder webClientBuilder,
        FocusAuthenticationStrategy authenticationStrategy
    ) {
        this.authenticationStrategy = authenticationStrategy;
        HttpClient httpClient = HttpClient.create()
            .responseTimeout(Duration.ofMillis(properties.getTimeoutMs()));
        this.webClient = webClientBuilder
            .baseUrl(properties.getBaseUrl())
            .clientConnector(new ReactorClientHttpConnector(httpClient))
            .build();
        this.retrySpec = Retry.backoff(3, Duration.ofMillis(300)).filter(throwable -> true);
    }

    public String issueCte(String reference, String payload) {
        return authorized(webClient.post()
                .uri(builder -> builder.path("/v2/cte").queryParam("ref", reference).build())
                .contentType(MediaType.TEXT_PLAIN)
                .body(BodyInserters.fromValue(payload)))
            .retrieve()
            .bodyToMono(String.class)
            .retryWhen(retrySpec)
            .block();
    }

    public String getCte(String reference) {
        return authorized(webClient.get().uri("/v2/cte/{ref}", reference))
            .retrieve()
            .bodyToMono(String.class)
            .retryWhen(retrySpec)
            .block();
    }

    public String getCte(String reference, boolean complete) {
        Optional<Integer> completeFlag = complete ? Optional.of(1) : Optional.empty();
        return authorized(webClient.get()
                .uri(builder -> builder.path("/v2/cte/{ref}")
                    .queryParamIfPresent("completa", completeFlag)
                    .build(reference)))
            .retrieve()
            .bodyToMono(String.class)
            .retryWhen(retrySpec)
            .block();
    }

    public byte[] getCteXml(String reference) {
        return authorized(webClient.get()
                .uri("/v2/cte/{ref}/xml", reference)
                .accept(MediaType.APPLICATION_XML))
            .retrieve()
            .bodyToMono(byte[].class)
            .retryWhen(retrySpec)
            .block();
    }

    public byte[] getCteXml(String reference, boolean complete) {
        Optional<Integer> completeFlag = complete ? Optional.of(1) : Optional.empty();
        return authorized(webClient.get()
                .uri(builder -> builder.path("/v2/cte/{ref}/xml")
                    .queryParamIfPresent("completa", completeFlag)
                    .build(reference))
                .accept(MediaType.APPLICATION_XML))
            .retrieve()
            .bodyToMono(byte[].class)
            .retryWhen(retrySpec)
            .block();
    }

    public byte[] getCtePdf(String reference) {
        return authorized(webClient.get()
                .uri("/v2/cte/{ref}/pdf", reference)
                .accept(MediaType.APPLICATION_PDF))
            .retrieve()
            .bodyToMono(byte[].class)
            .retryWhen(retrySpec)
            .block();
    }

    public String getCteByAccessKey(String accessKey) {
        return authorized(webClient.get().uri("/v2/cte/chave/{key}", accessKey))
            .retrieve()
            .bodyToMono(String.class)
            .retryWhen(retrySpec)
            .block();
    }

    public String cancelCte(String reference, String payload) {
        return authorized(webClient.post()
                .uri("/v2/cte/{ref}/cancelamento", reference)
                .contentType(MediaType.TEXT_PLAIN)
                .body(BodyInserters.fromValue(payload)))
            .retrieve()
            .bodyToMono(String.class)
            .retryWhen(retrySpec)
            .block();
    }

    public String sendCteEmail(String reference, String payload) {
        return authorized(webClient.post()
                .uri("/v2/cte/{ref}/email", reference)
                .contentType(MediaType.TEXT_PLAIN)
                .body(BodyInserters.fromValue(payload)))
            .retrieve()
            .bodyToMono(String.class)
            .retryWhen(retrySpec)
            .block();
    }

    public String postCteEvent(String reference, String event, String payload) {
        return authorized(webClient.post()
                .uri("/v2/cte/{ref}/{event}", reference, event)
                .contentType(MediaType.TEXT_PLAIN)
                .body(BodyInserters.fromValue(payload)))
            .retrieve()
            .bodyToMono(String.class)
            .retryWhen(retrySpec)
            .block();
    }

    public String createHook(String cnpj, String event, String url, FocusNfeCredentials credentials) {
        String webhookAuthorization = credentials.optionalWebhookAuthorization()
            .orElseThrow(() -> new IllegalStateException("Autorizacao de webhook ausente para o empreendimento"));
        if (!StringUtils.hasText(credentials.token())) {
            throw new IllegalStateException("Token da FocusNFe ausente para o empreendimento");
        }
        String basic = "Basic " + Base64.getEncoder()
            .encodeToString((credentials.token() + ":").getBytes(StandardCharsets.UTF_8));
        String payload = "{\"cnpj\":\"" + cnpj + "\",\"event\":\"" + event + "\",\"url\":\"" + url
            + "\",\"authorization\":\"" + webhookAuthorization + "\"}";
        return webClient.post()
            .uri("/v2/hooks")
            .header(HttpHeaders.AUTHORIZATION, basic)
            .contentType(MediaType.TEXT_PLAIN)
            .body(BodyInserters.fromValue(payload))
            .retrieve()
            .bodyToMono(String.class)
            .retryWhen(retrySpec)
            .block();
    }

    private WebClient.RequestHeadersSpec<?> authorized(WebClient.RequestHeadersSpec<?> request) {
        String headerValue = authenticationStrategy.headerValue();
        return request.header(HttpHeaders.AUTHORIZATION, headerValue);
    }
}
