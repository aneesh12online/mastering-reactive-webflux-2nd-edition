package com.aneesh.resilience;

import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.ConcurrencyLimit.ThrottlePolicy;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Service
public class PriceService {

    private final AtomicInteger attempts = new AtomicInteger();

    public int attempts() {
        return attempts.get();
    }

    public void reset() {
        attempts.set(0);
    }

    /** A dependency that fails a set number of times. */
    Mono<Integer> remote(int failures, Duration delay) {
        return Mono.defer(() -> {
            if (attempts.incrementAndGet() <= failures) {
                return Mono.error(new IllegalStateException("down"));
            }
            return Mono.just(900).delayElement(delay);
        });
    }

    /** Timeout, retry and fallback written with operators. */
    public Mono<Integer> price(int failures, Duration delay) {
        return remote(failures, delay)
                .timeout(Duration.ofMillis(200))
                .retryWhen(Retry.backoff(2, Duration.ofMillis(20))
                        .filter(e -> !(e instanceof TimeoutException)))
                .onErrorReturn(1000);
    }

    /** The same retry, declared with Spring Framework 7. */
    @Retryable(includes = IllegalStateException.class,
            maxRetries = 2, delay = 20)
    public Mono<Integer> annotatedPrice(int failures) {
        return remote(failures, Duration.ZERO);
    }

    /**
     * Careful: on a method returning Mono, the limit covers only
     * the building of the Mono, not the work it does later.
     */
    @ConcurrencyLimit(limit = 2, policy = ThrottlePolicy.REJECT)
    public Mono<Integer> limitedPrice() {
        return Mono.just(900).delayElement(Duration.ofMillis(200));
    }

    private final Bulkhead bulkhead = new Bulkhead(2);

    /** The reactive way: hold a permit until the call ends. */
    public Mono<Integer> guardedPrice() {
        return bulkhead.protect(
                Mono.just(900).delayElement(Duration.ofMillis(200)));
    }
}
