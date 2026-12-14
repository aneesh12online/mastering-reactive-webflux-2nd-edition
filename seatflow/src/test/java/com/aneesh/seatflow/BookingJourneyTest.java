package com.aneesh.seatflow;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.UUID;

import com.aneesh.seatflow.security.AuthController;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import reactor.netty.DisposableServer;
import reactor.netty.http.server.HttpServer;

@SpringBootTest(properties = {
        "seatflow.admin-password=admin-password-123",
        "seatflow.payment-timeout=500ms"
})
@AutoConfigureWebTestClient
class BookingJourneyTest {

    /** Refuses the VIP price and never answers for seat B1. */
    static final DisposableServer PAYMENTS = HttpServer.create()
            .port(0)
            .route(routes -> routes.post("/payments",
                    (request, response) -> request.receive()
                            .aggregate()
                            .asString()
                            .flatMap(body -> {
                                if (body.contains("9000")) {
                                    return response.status(402)
                                            .send();
                                }
                                if (body.contains("600")) {
                                    return reactor.core.publisher
                                            .Mono.never();
                                }
                                return response.send();
                            })))
            .bindNow();

    @DynamicPropertySource
    static void payments(DynamicPropertyRegistry registry) {
        registry.add("seatflow.payment-url",
                () -> "http://localhost:" + PAYMENTS.port());
    }

    @AfterAll
    static void stop() {
        PAYMENTS.disposeNow();
    }

    @Autowired
    WebTestClient client;

    private String signIn(String user, String password) {
        return client.post().uri("/auth/token")
                .bodyValue(new AuthController.Login(user, password))
                .exchange()
                .expectStatus().isOk()
                .returnResult(AuthController.Token.class)
                .getResponseBody()
                .blockFirst()
                .accessToken();
    }

    private String newCustomer(String name) {
        String password = "a-long-password-1";
        client.post().uri("/auth/register")
                .bodyValue(new AuthController.Signup(name, password))
                .exchange()
                .expectStatus().isCreated();
        return signIn(name, password);
    }

    private WebTestClient.ResponseSpec book(String token,
            int seatId, String key) {
        return client.post().uri("/api/bookings")
                .headers(h -> h.setBearerAuth(token))
                .header("Idempotency-Key", key)
                .bodyValue(Map.of("seatId", seatId))
                .exchange();
    }

    @Test
    void aSeatCanBeBookedOnlyOnce() {
        String asha = newCustomer("asha");
        String ravi = newCustomer("ravi");
        String key = UUID.randomUUID().toString();

        book(asha, 1, key).expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.status").isEqualTo("CONFIRMED");
        // The same key again: same answer, no second charge
        book(asha, 1, key).expectStatus().isCreated();
        book(ravi, 1, "other").expectStatus().isEqualTo(409);
    }

    @Test
    void aRefusedPaymentFreesTheSeat() {
        String meena = newCustomer("meena");

        book(meena, 4, "vip-1").expectStatus().isEqualTo(402);
        book(meena, 4, "vip-1").expectStatus().isEqualTo(402);

        client.get().uri("/api/events/1/seats")
                .exchange()
                .expectBody()
                .jsonPath("$[?(@.label=='VIP')].status")
                .value(Object.class, status -> assertThat(
                        status.toString()).contains("AVAILABLE"));
    }

    @Test
    void anUnknownOutcomeKeepsTheSeatHeld() {
        String john = newCustomer("john");

        book(john, 3, "b1-1").expectStatus().isAccepted()
                .expectBody()
                .jsonPath("$.status").isEqualTo("PENDING");
    }

    @Test
    void onlyAdminsCreateEvents() {
        String lee = newCustomer("lee");
        var event = Map.of(
                "name", "Jazz", "venue", "Goa",
                "startsAt", "2030-01-01T18:00:00Z",
                "seats", java.util.List.of(
                        Map.of("label", "A1", "price", 500)));

        client.post().uri("/api/events")
                .headers(h -> h.setBearerAuth(lee))
                .bodyValue(event)
                .exchange()
                .expectStatus().isForbidden();

        String admin = signIn("admin", "admin-password-123");
        client.post().uri("/api/events")
                .headers(h -> h.setBearerAuth(admin))
                .bodyValue(event)
                .exchange()
                .expectStatus().isCreated();
    }
}
