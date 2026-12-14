package com.aneesh.reactor;

import java.time.Duration;
import java.util.List;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** A pretend seat catalogue used by the operator examples. */
public class Seats {

    public record Seat(String label, int price, boolean free) { }

    private final List<Seat> seats = List.of(
            new Seat("A1", 90, true),
            new Seat("A2", 90, false),
            new Seat("B1", 60, true),
            new Seat("B2", 60, true));

    public Flux<Seat> all() {
        return Flux.fromIterable(seats);
    }

    public Flux<String> freeLabels() {
        return all()
                .filter(Seat::free)
                .map(Seat::label);
    }

    public Mono<Integer> totalFreeValue() {
        return all()
                .filter(Seat::free)
                .reduce(0, (sum, seat) -> sum + seat.price());
    }

    public Mono<Seat> byLabel(String label) {
        return all()
                .filter(seat -> seat.label().equals(label))
                .next();
    }

    public Mono<String> describe(String label) {
        return byLabel(label)
                .map(s -> s.label() + " costs " + s.price())
                .defaultIfEmpty("No seat " + label);
    }

    /** Simulates a slow price lookup, one call per seat. */
    public Mono<Integer> priceWithFee(Seat seat) {
        return Mono.just(seat.price() + 5)
                .delayElement(Duration.ofMillis(100));
    }

    public Flux<Integer> pricesInOrder() {
        return all().concatMap(this::priceWithFee);
    }

    public Flux<Integer> pricesConcurrently() {
        return all().flatMapSequential(this::priceWithFee, 4);
    }
}
