package com.aneesh.observe;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ObserveTest {

    @Autowired
    WebTestClient client;

    @Test
    void keepsTheRequestIdAcrossThreads() {
        client.get().uri("/api/quotes/A1")
                .header("X-Request-Id", "test-123")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("X-Request-Id", "test-123")
                .expectBody(String.class).isEqualTo("test-123");
    }

    @Test
    void countsQuotes() {
        client.get().uri("/api/quotes/A2").exchange();

        client.get().uri("/actuator/metrics/seatflow.quotes")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("seatflow.quotes");
    }

    @Test
    void reportsHealth() {
        client.get().uri("/actuator/health/readiness")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }
}
