package com.aneesh.first;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class EventControllerTest {

    @Autowired
    WebTestClient client;

    @Test
    void listsEvents() {
        client.get().uri("/events")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].venue").isEqualTo("Kochi");
    }

    @Test
    void unknownEventIsEmpty() {
        client.get().uri("/events/99")
                .exchange()
                .expectStatus().isOk()
                .expectBody().isEmpty();
    }

    @Test
    void runsOnAnEventLoopThread() {
        client.get().uri("/events/thread")
                .exchange()
                .expectBody(String.class)
                .value(name -> assertThat(name)
                        .contains("http-nio"));
    }
}
