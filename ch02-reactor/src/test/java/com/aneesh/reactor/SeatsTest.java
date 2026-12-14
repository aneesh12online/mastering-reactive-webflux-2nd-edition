package com.aneesh.reactor;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

class SeatsTest {

    private final Seats seats = new Seats();

    @Test
    void listsFreeSeats() {
        StepVerifier.create(seats.freeLabels())
                .expectNext("A1", "B1", "B2")
                .verifyComplete();
    }

    @Test
    void addsUpFreeSeats() {
        StepVerifier.create(seats.totalFreeValue())
                .expectNext(210)
                .verifyComplete();
    }

    @Test
    void handlesAMissingSeat() {
        StepVerifier.create(seats.describe("Z9"))
                .expectNext("No seat Z9")
                .verifyComplete();
    }

    @Test
    void concatMapWaitsForEachCall() {
        StepVerifier.withVirtualTime(seats::pricesInOrder)
                .thenAwait(Duration.ofMillis(400))
                .expectNext(95, 95, 65, 65)
                .verifyComplete();
    }

    @Test
    void flatMapSequentialRunsCallsTogether() {
        StepVerifier.withVirtualTime(seats::pricesConcurrently)
                .thenAwait(Duration.ofMillis(100))
                .expectNext(95, 95, 65, 65)
                .verifyComplete();
    }
}
