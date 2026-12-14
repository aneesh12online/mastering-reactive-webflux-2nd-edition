package com.aneesh.realtime;

import java.time.Duration;

import org.springframework.stereotype.Component;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/** One producer, many listeners, latest values replayed. */
@Component
public class SeatFeed {

    private final Sinks.Many<SeatEvent> sink =
            Sinks.many().replay().limit(10);

    public void publish(SeatEvent event) {
        // Retries briefly if two threads publish at once
        sink.emitNext(event,
                Sinks.EmitFailureHandler.busyLooping(
                        Duration.ofMillis(100)));
    }

    public Flux<SeatEvent> events() {
        return sink.asFlux();
    }
}
