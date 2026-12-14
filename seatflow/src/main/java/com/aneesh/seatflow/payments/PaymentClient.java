package com.aneesh.seatflow.payments;

import com.aneesh.seatflow.SeatFlowProperties;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@Component
public class PaymentClient {

    public record Charge(long bookingId, int amount) { }

    public static class RefusedException extends RuntimeException { }

    private final WebClient client;
    private final SeatFlowProperties properties;

    public PaymentClient(WebClient.Builder builder,
            SeatFlowProperties properties) {
        this.client = builder.build();
        this.properties = properties;
    }

    /** A 4xx means "no". Anything else means "we do not know". */
    public Mono<Void> charge(Charge charge) {
        return client.post()
                .uri(properties.paymentUrl() + "/payments")
                .header("Idempotency-Key",
                        "booking-" + charge.bookingId())
                .bodyValue(charge)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        response -> Mono.error(new RefusedException()))
                .toBodilessEntity()
                .timeout(properties.paymentTimeout())
                .then();
    }
}
