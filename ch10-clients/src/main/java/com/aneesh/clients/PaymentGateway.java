package com.aneesh.clients;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** The same calls written directly against WebClient. */
@Service
public class PaymentGateway {

    private final WebClient client;

    public PaymentGateway(WebClient.Builder builder,
            PaymentProperties properties) {
        this.client = builder
                .baseUrl(properties.baseUrl())
                .defaultHeader("X-Caller", "seatflow")
                .build();
    }

    public Mono<Payment> charge(String bookingId, int amount) {
        return client.post()
                .uri("/payments")
                .bodyValue(new PaymentClient.Charge(bookingId, amount))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        response -> Mono.error(
                                new ResponseStatusException(
                                        HttpStatus.UNPROCESSABLE_CONTENT,
                                        "Payment refused")))
                .bodyToMono(Payment.class);
    }

    /** Newline-delimited JSON, decoded as it arrives. */
    public Flux<Payment> history() {
        return client.get()
                .uri("/payments/history")
                .retrieve()
                .bodyToFlux(Payment.class);
    }
}
