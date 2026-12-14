package com.aneesh.realtime;

import java.time.Duration;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;

@RestController
public class SeatController {

    private final SeatFeed feed;

    public SeatController(SeatFeed feed) {
        this.feed = feed;
    }

    @PostMapping("/api/seat-events")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void publish(@RequestBody SeatEvent event) {
        feed.publish(event);
    }

    @GetMapping(path = "/api/seat-events",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<SeatEvent>> stream() {
        var seats = feed.events()
                .map(e -> ServerSentEvent.builder(e)
                        .event("seat")
                        .build());
        // Comments keep idle connections open through proxies
        var heartbeats = Flux.interval(Duration.ofSeconds(15))
                .map(n -> ServerSentEvent.<SeatEvent>builder()
                        .comment("keep-alive")
                        .build());
        return Flux.merge(seats, heartbeats);
    }
}
