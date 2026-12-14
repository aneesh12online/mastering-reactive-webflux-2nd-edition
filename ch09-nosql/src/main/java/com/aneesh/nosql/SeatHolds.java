package com.aneesh.nosql;

import java.time.Duration;
import java.util.List;

import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;

/** A seat held for a few minutes while the customer pays. */
@Component
public class SeatHolds {

    /** Delete the key only if this customer still owns it. */
    private static final RedisScript<Long> RELEASE = RedisScript.of(
            "if redis.call('get', KEYS[1]) == ARGV[1] "
                    + "then return redis.call('del', KEYS[1]) "
                    + "else return 0 end",
            Long.class);

    private final ReactiveStringRedisTemplate redis;

    public SeatHolds(ReactiveStringRedisTemplate redis) {
        this.redis = redis;
    }

    public Mono<Boolean> hold(long eventId, String seat,
            String customer, Duration ttl) {
        return redis.opsForValue()
                .setIfAbsent(key(eventId, seat), customer, ttl);
    }

    public Mono<Boolean> release(long eventId, String seat,
            String customer) {
        return redis.execute(RELEASE,
                        List.of(key(eventId, seat)),
                        List.of(customer))
                .next()
                .map(deleted -> deleted == 1);
    }

    private static String key(long eventId, String seat) {
        return "hold:" + eventId + ":" + seat;
    }
}
