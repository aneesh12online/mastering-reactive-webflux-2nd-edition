package com.aneesh.rsocket;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.rsocket.server.LocalRSocketServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.messaging.rsocket.RSocketRequester;

import com.aneesh.rsocket.SeatMessages.Problem;
import com.aneesh.rsocket.SeatMessages.Seat;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@SpringBootTest(properties = "spring.rsocket.server.port=0")
class RSocketTest {

    @Autowired
    RSocketRequester.Builder builder;

    @Autowired
    SeatController controller;

    @LocalRSocketServerPort
    int port;

    RSocketRequester requester;

    @BeforeEach
    void connect() {
        requester = builder.tcp("localhost", port);
    }

    @AfterEach
    void disconnect() {
        requester.dispose();
    }

    @Test
    void requestResponse() {
        StepVerifier.create(requester.route("seats.find.{label}", "A1")
                        .retrieveMono(Seat.class))
                .expectNext(new Seat(1, "A1", true))
                .verifyComplete();
    }

    @Test
    void anUnknownSeatIsAProblem() {
        StepVerifier.create(requester.route("seats.find.{label}", "Z9")
                        .retrieveMono(Problem.class))
                .expectNext(new Problem("No seat Z9"))
                .verifyComplete();
    }

    @Test
    void requestStreamHonoursDemand() {
        StepVerifier.create(requester.route("seats.list")
                        .data(1L)
                        .retrieveFlux(Seat.class), 1)
                .expectNextCount(1)
                .thenRequest(2)
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    void fireAndForget() throws InterruptedException {
        int before = controller.views.get();

        requester.route("seats.viewed").data("A1").send()
                .block(Duration.ofSeconds(5));

        for (int i = 0; i < 50
                && controller.views.get() == before; i++) {
            Thread.sleep(20);
        }
        assertThat(controller.views.get()).isEqualTo(before + 1);
    }

    @Test
    void channel() {
        StepVerifier.create(requester.route("seats.prices")
                        .data(Flux.just("A1", "B2"), String.class)
                        .retrieveFlux(Integer.class))
                .expectNext(120, 80)
                .verifyComplete();
    }
}
