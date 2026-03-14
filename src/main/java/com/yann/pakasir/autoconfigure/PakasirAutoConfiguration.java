package com.yann.pakasir.autoconfigure;

import com.yann.pakasir.client.PakasirClient;
import com.yann.pakasir.client.PakasirReactiveClient;
import com.yann.pakasir.webhook.WebhookController;
import com.yann.pakasir.webhook.WebhookDispatcher;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

@AutoConfiguration
@EnableConfigurationProperties(PakasirProperties.class)
public class PakasirAutoConfiguration {

    // ─── Blocking Client (RestClient + virtual threads) ───────────────────────

    @Bean
    @ConditionalOnMissingBean
    public RestClient pakasirRestClient(PakasirProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("Accept", "application/json")
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public PakasirClient pakasirClient(RestClient pakasirRestClient, PakasirProperties properties) {
        return new PakasirClient(pakasirRestClient, properties);
    }

    // ─── Reactive Client (WebClient + Project Reactor) ────────────────────────

    @Configuration
    @ConditionalOnClass(WebClient.class)
    static class ReactiveConfiguration {

        @Bean
        @ConditionalOnMissingBean(name = "pakasirWebClient")
        public WebClient pakasirWebClient(PakasirProperties properties) {
            return WebClient.builder()
                    .baseUrl(properties.getBaseUrl())
                    .defaultHeader("Content-Type", "application/json")
                    .defaultHeader("Accept", "application/json")
                    .build();
        }

        @Bean
        @ConditionalOnMissingBean
        public PakasirReactiveClient pakasirReactiveClient(WebClient pakasirWebClient,
                                                            PakasirProperties properties) {
            return new PakasirReactiveClient(pakasirWebClient, properties);
        }
    }

    // ─── Webhook Support ──────────────────────────────────────────────────────

    @Bean
    @ConditionalOnMissingBean
    public WebhookDispatcher pakasirWebhookDispatcher() {
        return new WebhookDispatcher();
    }

    @Configuration
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    static class WebhookMvcConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public WebhookController pakasirWebhookController(WebhookDispatcher dispatcher,
                                                          PakasirProperties properties) {
            return new WebhookController(dispatcher, properties);
        }
    }
}
