package com.aneesh.nosql;

import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Publish and subscribe, so every instance hears the news. */
@Component
public class SeatNews {

    private static final String CHANNEL = "seat-news";

    private final ReactiveStringRedisTemplate redis;

    public SeatNews(ReactiveStringRedisTemplate redis) {
        this.redis = redis;
    }

    /** Emits the number of subscribers that received it. */
    public Mono<Long> publish(String news) {
        return redis.convertAndSend(CHANNEL, news);
    }

    /** Waits until Redis confirms the subscription. */
    public Mono<Flux<String>> listen() {
        return redis.listenToLater(ChannelTopic.of(CHANNEL))
                .map(messages -> messages
                        .map(message -> message.getMessage()));
    }
}
