package com.aneesh.resilience;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@SpringBootTest
class ResilienceTest {

    @Autowired
    PriceService prices;

    @BeforeEach
    void reset() {
        prices.reset();
    }

    @Test
    void retriesAShortFailure() {
        StepVerifier.create(prices.price(2, Duration.ZERO))
                .expectNext(900)
                .verifyComplete();
        assertThat(prices.attempts()).isEqualTo(3);
    }

    @Test
    void fallsBackWhenTheCallIsSlow() {
        StepVerifier.create(prices.price(0, Duration.ofSeconds(5)))
                .expectNext(1000)
                .verifyComplete();
    }

    @Test
    void retriesByAnnotationToo() {
        StepVerifier.create(prices.annotatedPrice(2))
                .expectNext(900)
                .verifyComplete();
        assertThat(prices.attempts()).isEqualTo(3);
    }

    @Test
    void theAnnotationDoesNotLimitAMono() {
        var calls = Flux.range(1, 3)
                .flatMap(n -> prices.limitedPrice(), 3);

        StepVerifier.create(calls)
                .expectNext(900, 900, 900)
                .verifyComplete();
    }

    @Test
    void theBulkheadRefusesTheThirdCall() {
        var calls = Flux.range(1, 3)
                .flatMapDelayError(
                        n -> prices.guardedPrice(), 3, 1);

        StepVerifier.create(calls)
                .expectNext(900, 900)
                .expectError(Bulkhead.FullException.class)
                .verify();
    }

    @Test
    void batchesByCount() {
        var batches = Backpressure.batch(Flux.range(1, 120));

        StepVerifier.create(batches.map(list -> list.size()))
                .expectNext(50, 50, 20)
                .verifyComplete();
    }
}
