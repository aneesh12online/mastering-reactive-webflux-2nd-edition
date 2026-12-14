package com.aneesh.seatflow.events;

import java.time.Duration;

import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;

@RestController
public class SeatStreamController {

    private final SeatFeed feed;

    public SeatStreamController(SeatFeed feed) {
        this.feed = feed;
    }

    @GetMapping(path = "/api/seat-events",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<SeatFeed.Change>> stream() {
        var changes = feed.changes()
                .map(c -> ServerSentEvent.builder(c)
                        .event("seat")
                        .build());
        var heartbeats = Flux.interval(
                        Duration.ZERO, Duration.ofSeconds(15))
                .map(n -> ServerSentEvent.<SeatFeed.Change>builder()
                        .comment("keep-alive")
                        .build());
        return Flux.merge(changes, heartbeats);
    }
}
