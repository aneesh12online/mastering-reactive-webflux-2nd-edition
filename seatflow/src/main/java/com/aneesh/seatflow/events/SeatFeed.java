package com.aneesh.seatflow.events;

import java.time.Duration;

import org.springframework.stereotype.Component;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/** Live seat changes for every connected browser. */
@Component
public class SeatFeed {

    public record Change(long eventId, String seat,
            String status) { }

    private final Sinks.Many<Change> sink =
            Sinks.many().multicast().directBestEffort();

    public void publish(Seat seat) {
        sink.emitNext(
                new Change(seat.eventId(), seat.label(),
                        seat.status()),
                Sinks.EmitFailureHandler.busyLooping(
                        Duration.ofMillis(100)));
    }

    public Flux<Change> changes() {
        return sink.asFlux();
    }
}
