package com.aneesh.nosql;

import java.time.Duration;

import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;

/** Cache-aside: read Redis first, compute on a miss, then store. */
@Component
public class RatingCache {

    private static final Duration TTL = Duration.ofSeconds(30);

    private final ReactiveStringRedisTemplate redis;
    private final RatingReport report;

    public RatingCache(ReactiveStringRedisTemplate redis,
            RatingReport report) {
        this.redis = redis;
        this.report = report;
    }

    public Mono<Double> average(long eventId) {
        String key = "rating:" + eventId;
        return redis.opsForValue().get(key)
                .map(Double::valueOf)
                .switchIfEmpty(Mono.defer(() -> report
                        .forEvent(eventId)
                        .map(RatingReport.Rating::average)
                        .delayUntil(v -> redis.opsForValue()
                                .set(key, v.toString(), TTL))));
    }

    public Mono<Boolean> evict(long eventId) {
        return redis.delete("rating:" + eventId)
                .map(count -> count > 0);
    }
}
