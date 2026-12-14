package com.aneesh.observe;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

/** Gives every request an id that survives thread switches. */
@Component
public class CorrelationFilter implements WebFilter {

    public static final String KEY = "requestId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
            WebFilterChain chain) {
        String id = Optional.ofNullable(exchange.getRequest()
                        .getHeaders().getFirst("X-Request-Id"))
                .filter(value -> value.matches("[\\w-]{1,64}"))
                .orElseGet(() -> UUID.randomUUID().toString());
        exchange.getResponse().getHeaders().set("X-Request-Id", id);
        return chain.filter(exchange)
                .contextWrite(context -> context.put(KEY, id));
    }
}
