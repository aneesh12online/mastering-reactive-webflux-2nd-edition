package com.aneesh.reactor;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

class PitfallsTest {

    private final Pitfalls pitfalls = new Pitfalls();

    @Test
    void assemblingDoesNotRunAnything() {
        pitfalls.lazyCall();
        assertThat(pitfalls.calls()).isZero();
    }

    @Test
    void retriesUntilItWorks() {
        StepVerifier.create(pitfalls.flakyWithRetry())
                .expectNext("ok")
                .verifyComplete();
        assertThat(pitfalls.calls()).isEqualTo(3);
    }

    @Test
    void recoversFromBadInput() {
        StepVerifier.create(pitfalls.parseSeatNumber("x"))
                .expectNext(-1)
                .verifyComplete();
    }

    @Test
    void blockingWorkLeavesTheCallerThread() {
        StepVerifier.create(pitfalls.blockingLookup())
                .assertNext(name ->
                        assertThat(name).startsWith("boundedElastic"))
                .verifyComplete();
    }

    @Test
    void readsFromTheContext() {
        StepVerifier.create(pitfalls.greetFromContext())
                .expectNext("user asha")
                .verifyComplete();
    }

    @Test
    void takesOnlyWhatItAsksFor() {
        StepVerifier.create(pitfalls.ticks(), 0)
                .thenRequest(3)
                .expectNextCount(3)
                .thenCancel()
                .verify();
    }
}
