package com.aneesh.errors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ErrorsTest {

    @Autowired
    WebTestClient client;

    @Test
    void rejectsAnInvalidEvent() {
        client.post().uri("/api/events")
                .bodyValue(new EventRequest("", "Goa", 0))
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(2);
    }

    @Test
    void describesAMissingEvent() {
        client.get().uri("/api/events/42")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.eventId").isEqualTo(42)
                .jsonPath("$.detail")
                .isEqualTo("Event 42 does not exist");
    }

    @Test
    void defaultsToVersionOne() {
        client.get().uri("/api/seats")
                .exchange()
                .expectBody()
                .jsonPath("$[0].price").isEqualTo(900);
    }

    @Test
    void servesVersionTwoWhenAsked() {
        client.get().uri("/api/seats")
                .header("API-Version", "2")
                .exchange()
                .expectBody()
                .jsonPath("$[0].price.currency").isEqualTo("INR");
    }

    @Test
    void rejectsAnUnknownVersion() {
        client.get().uri("/api/seats")
                .header("API-Version", "9")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void publishesAnOpenApiDocument() {
        client.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk();
    }
}
