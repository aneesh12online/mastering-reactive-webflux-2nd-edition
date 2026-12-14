package com.aneesh.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;

import reactor.test.StepVerifier;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class WebTest {

    @Autowired
    WebTestClient client;

    @Test
    void createsAndReadsAnEvent() {
        client.post().uri("/api/events")
                .bodyValue(new Event(null, "Jazz", "Goa"))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists("Location");

        client.get().uri("/api/events?venue=goa")
                .exchange()
                .expectBody()
                .jsonPath("$[0].name").isEqualTo("Jazz");
    }

    @Test
    void replacingAMissingEventIs404() {
        client.put().uri("/api/events/999")
                .bodyValue(new Event(null, "Jazz", "Goa"))
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void functionalRouteReportsMissingEvents() {
        client.get().uri("/fn/events/404")
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().valueEquals("X-Style", "functional");
    }

    @Test
    void streamsNdjson() {
        client.post().uri("/fn/events")
                .bodyValue(new Event(null, "Folk", "Pune"))
                .exchange()
                .expectStatus().isCreated();

        var body = client.get().uri("/fn/events/stream")
                .exchange()
                .expectHeader()
                .contentTypeCompatibleWith(
                        MediaType.APPLICATION_NDJSON)
                .returnResult(Event.class)
                .getResponseBody();

        StepVerifier.create(body.take(1))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void countsSeatsInAnUploadedPlan() {
        var builder = new MultipartBodyBuilder();
        byte[] csv = "A1,90\nA2,90\n".getBytes();
        builder.part("file", new ByteArrayResource(csv))
                .filename("plan.csv");

        client.post().uri("/api/seat-plans")
                .body(BodyInserters.fromMultipartData(builder.build()))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.seats").isEqualTo(2);
    }
}
