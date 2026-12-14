package com.aneesh.resilience;

import java.util.concurrent.Semaphore;

import reactor.core.publisher.Mono;
import reactor.core.publisher.SignalType;

/** Refuses work beyond a fixed number of calls in flight. */
public class Bulkhead {

    public static class FullException extends RuntimeException { }

    private final Semaphore permits;

    public Bulkhead(int limit) {
        this.permits = new Semaphore(limit);
    }

    public <T> Mono<T> protect(Mono<T> call) {
        return Mono.defer(() -> {
            if (!permits.tryAcquire()) {
                return Mono.error(new FullException());
            }
            // Runs on success, error and cancellation alike
            return call.doFinally(
                    (SignalType signal) -> permits.release());
        });
    }
}
