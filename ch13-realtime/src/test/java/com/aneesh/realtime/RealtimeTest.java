package com.aneesh.realtime;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;

import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.test.StepVerifier;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class RealtimeTest {

    @Autowired
    WebTestClient client;

    @Autowired
    SeatFeed feed;

    @LocalServerPort
    int port;

    @Test
    void streamsSeatEvents() {
        feed.publish(new SeatEvent("A1", "BOOKED"));

        var events = client.get().uri("/api/seat-events")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .returnResult(SeatEvent.class)
                .getResponseBody();

        StepVerifier.create(events)
                .assertNext(e -> assertThat(e.seat()).isNotBlank())
                .thenCancel()
                .verify(Duration.ofSeconds(5));
    }

    @Test
    void holdsASeatOverAWebSocket() {
        Sinks.One<String> reply = Sinks.one();
        var uri = URI.create("ws://localhost:" + port + "/ws/seats");

        new ReactorNettyWebSocketClient()
                .execute(uri, session -> session
                        .send(Mono.just(
                                session.textMessage("HOLD B2")))
                        .thenMany(session.receive()
                                .map(WebSocketMessage::getPayloadAsText)
                                .filter("B2 HELD"::equals)
                                .take(1)
                                .doOnNext(reply::tryEmitValue))
                        .then())
                .block(Duration.ofSeconds(5));

        StepVerifier.create(reply.asMono())
                .expectNext("B2 HELD")
                .verifyComplete();
    }
}
