package com.aneesh.reactor;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.retry.Retry;

/** Errors, laziness, schedulers and context. */
public class Pitfalls {

    private final AtomicInteger calls = new AtomicInteger();

    public int calls() {
        return calls.get();
    }

    /** Nothing happens until someone subscribes. */
    public Mono<String> lazyCall() {
        return Mono.fromSupplier(() -> "call " + calls.incrementAndGet());
    }

    /** Fails twice, then succeeds. */
    public Mono<String> flaky() {
        return Mono.fromCallable(() -> {
            if (calls.incrementAndGet() < 3) {
                throw new IllegalStateException("busy");
            }
            return "ok";
        });
    }

    public Mono<String> flakyWithRetry() {
        return flaky().retryWhen(
                Retry.backoff(3, Duration.ofMillis(10)));
    }

    public Mono<Integer> parseSeatNumber(String text) {
        return Mono.just(text)
                .map(Integer::parseInt)
                .onErrorResume(NumberFormatException.class,
                        e -> Mono.just(-1));
    }

    /** Runs a blocking call away from the event loop. */
    public Mono<String> blockingLookup() {
        return Mono.fromCallable(() -> {
                    Thread.sleep(50); // stands in for blocking I/O
                    return Thread.currentThread().getName();
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<String> greetFromContext() {
        return Mono.deferContextual(ctx ->
                        Mono.just("user " + ctx.get("user")))
                .contextWrite(ctx -> ctx.put("user", "asha"));
    }

    /** A producer far faster than its consumer. */
    public Flux<Long> ticks() {
        return Flux.interval(Duration.ofMillis(1))
                .onBackpressureDrop();
    }
}
