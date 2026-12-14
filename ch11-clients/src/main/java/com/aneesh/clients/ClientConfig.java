package com.aneesh.clients;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.support.WebClientHttpServiceGroupConfigurer;

import reactor.core.publisher.Mono;

@Configuration
@EnableConfigurationProperties(PaymentProperties.class)
public class ClientConfig {

    /** Copies the caller's Authorization header to outgoing calls. */
    static ExchangeFilterFunction relayToken() {
        return (request, next) -> Mono.deferContextual(context -> {
            String token = context.getOrDefault(
                    HttpHeaders.AUTHORIZATION, "");
            if (token.isEmpty()) {
                return next.exchange(request);
            }
            return next.exchange(ClientRequest.from(request)
                    .header(HttpHeaders.AUTHORIZATION, token)
                    .build());
        });
    }

    @Bean
    WebClientHttpServiceGroupConfigurer serviceClients() {
        return groups -> groups.forEachClient(
                (group, builder) -> builder.filter(relayToken()));
    }
}
