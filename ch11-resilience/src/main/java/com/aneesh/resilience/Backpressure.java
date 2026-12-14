package com.aneesh.resilience;

import java.time.Duration;
import java.util.List;

import reactor.core.publisher.BufferOverflowStrategy;
import reactor.core.publisher.Flux;

/** Four answers to a producer that is faster than its consumer. */
public final class Backpressure {

    private Backpressure() { }

    public static Flux<Integer> askInBatches(Flux<Integer> source) {
        return source.limitRate(100);
    }

    public static Flux<Integer> buffer(Flux<Integer> source) {
        return source.onBackpressureBuffer(
                1000, BufferOverflowStrategy.DROP_OLDEST);
    }

    public static Flux<Integer> dropWhenBusy(Flux<Integer> source) {
        return source.onBackpressureDrop();
    }

    public static Flux<List<Integer>> batch(Flux<Integer> source) {
        return source.bufferTimeout(50, Duration.ofMillis(100));
    }
}
