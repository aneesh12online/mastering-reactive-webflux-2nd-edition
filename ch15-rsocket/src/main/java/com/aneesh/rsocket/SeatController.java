package com.aneesh.rsocket;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import com.aneesh.rsocket.SeatMessages.Problem;
import com.aneesh.rsocket.SeatMessages.Seat;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** One method for each of the four interaction models. */
@Controller
public class SeatController {

    private static final List<Seat> SEATS = List.of(
            new Seat(1, "A1", true),
            new Seat(1, "A2", false),
            new Seat(1, "A3", true));

    final AtomicInteger views = new AtomicInteger();

    /** Request-response: one request, one reply. */
    @MessageMapping("seats.find.{label}")
    public Mono<Seat> find(@DestinationVariable String label) {
        return Flux.fromIterable(SEATS)
                .filter(s -> s.label().equals(label))
                .next()
                .switchIfEmpty(Mono.error(() ->
                        new IllegalArgumentException(
                                "No seat " + label)));
    }

    /** Request-stream: one request, many replies. */
    @MessageMapping("seats.list")
    public Flux<Seat> list(long eventId) {
        return Flux.fromIterable(SEATS)
                .filter(s -> s.eventId() == eventId)
                .delayElements(Duration.ofMillis(10));
    }

    /** Fire-and-forget: no reply at all. */
    @MessageMapping("seats.viewed")
    public Mono<Void> viewed(String label) {
        return Mono.fromRunnable(views::incrementAndGet);
    }

    /** Channel: streams in both directions. */
    @MessageMapping("seats.prices")
    public Flux<Integer> prices(Flux<String> labels) {
        return labels.map(l -> l.startsWith("A") ? 120 : 80);
    }

    @MessageExceptionHandler
    public Mono<Problem> problem(IllegalArgumentException e) {
        return Mono.just(new Problem(e.getMessage()));
    }
}
