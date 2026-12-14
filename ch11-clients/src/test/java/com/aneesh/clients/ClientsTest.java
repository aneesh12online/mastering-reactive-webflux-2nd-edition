package com.aneesh.clients;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import reactor.core.publisher.Mono;
import reactor.netty.DisposableServer;
import reactor.netty.http.server.HttpServer;
import reactor.test.StepVerifier;

@SpringBootTest
@AutoConfigureWebTestClient
class ClientsTest {

    /** A stand-in for the payment service. */
    static final DisposableServer STUB = HttpServer.create()
            .port(0)
            .route(routes -> routes
                    .get("/payments/history", (req, res) -> res
                            .header("Content-Type",
                                    "application/x-ndjson")
                            .sendString(Mono.just(
                                    json("b1") + "\n"
                                            + json("b2") + "\n")))
                    .get("/payments/{id}", (req, res) -> res
                            .header("Content-Type", "application/json")
                            .header("X-Seen-Auth", "yes")
                            .sendString(Mono.just(json(
                                    req.requestHeaders()
                                            .get("Authorization")))))
                    .post("/payments", (req, res) -> res
                            .status(402)
                            .send()))
            .bindNow();

    static String json(String id) {
        return "{\"bookingId\":\"" + id
                + "\",\"amount\":900,\"status\":\"PAID\"}";
    }

    @DynamicPropertySource
    static void url(DynamicPropertyRegistry registry) {
        registry.add("payments.base-url",
                () -> "http://localhost:" + STUB.port());
    }

    @AfterAll
    static void stop() {
        STUB.disposeNow();
    }

    @Autowired
    WebTestClient client;

    @Autowired
    PaymentGateway gateway;

    @Test
    void relaysTheCallersToken() {
        client.get().uri("/api/bookings/b7/payment")
                .header("Authorization", "Bearer abc")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Payment.class)
                .value(p -> assertThat(p.bookingId())
                        .isEqualTo("Bearer abc"));
    }

    @Test
    void turnsARefusalIntoOurOwnError() {
        client.post().uri("/api/charges")
                .bodyValue(new PaymentClient.Charge("b1", 900))
                .exchange()
                .expectStatus().isEqualTo(422);
    }

    @Test
    void decodesAStream() {
        StepVerifier.create(gateway.history().map(Payment::bookingId))
                .expectNext("b1", "b2")
                .verifyComplete();
    }
}
