package com.aneesh.service;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class EventApiTest {

    private static final Instant LATER =
            Instant.parse("2030-06-01T18:00:00Z");

    @Autowired
    WebTestClient client;

    @Test
    void createsThenUpdates() {
        var created = client.post().uri("/api/events")
                .bodyValue(new EventRequest("Jazz", "Goa", LATER))
                .exchange()
                .expectStatus().isCreated()
                .returnResult(Event.class)
                .getResponseBody()
                .blockFirst();

        client.put().uri("/api/events/{id}", created.id())
                .bodyValue(new EventRequest("Jazz Night", "Goa",
                        LATER))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Jazz Night");
    }

    @Test
    void updatingAMissingEventIs404() {
        client.put().uri("/api/events/999")
                .bodyValue(new EventRequest("X", "Y", LATER))
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void aVenueCannotBeBookedTwice() {
        var first = new EventRequest("Folk", "Pune", LATER);
        client.post().uri("/api/events").bodyValue(first)
                .exchange()
                .expectStatus().isCreated();

        client.post().uri("/api/events").bodyValue(first)
                .exchange()
                .expectStatus().isEqualTo(409);
    }
}
