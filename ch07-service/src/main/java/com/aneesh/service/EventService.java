package com.aneesh.service;

import java.time.Clock;
import java.util.Objects;

import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

/** The business rules. It knows nothing about HTTP. */
@Service
public class EventService {

    private final EventRepository events;
    private final SeatRepository seats;
    private final Clock clock;

    public EventService(EventRepository events,
            SeatRepository seats, Clock clock) {
        this.events = events;
        this.seats = seats;
        this.clock = clock;
    }

    public Mono<EventDetails> details(long id) {
        var free = seats.findByEventIdOrderByLabel(id)
                .filter(Seat::isFree)
                .map(Seat::label)
                .collectList();
        return Mono.zip(existing(id), free)
                .map(t -> toDetails(t.getT1(), t.getT2()));
    }

    public Mono<Event> create(EventRequest request) {
        return validate(request)
                .flatMap(this::venueIsFree)
                .map(r -> new Event(null, r.name(), r.venue(),
                        r.startsAt()))
                .flatMap(events::save);
    }

    public Mono<Event> update(long id, EventRequest request) {
        return validate(request)
                .flatMap(r -> existing(id))
                .flatMap(old -> moved(old, request)
                        ? venueIsFree(request).thenReturn(old)
                        : Mono.just(old))
                .map(old -> new Event(old.id(), request.name(),
                        request.venue(), request.startsAt()))
                .flatMap(events::save);
    }

    private Mono<Event> existing(long id) {
        return events.findById(id)
                .switchIfEmpty(Mono.error(
                        () -> new EventNotFoundException(id)));
    }

    private Mono<EventRequest> validate(EventRequest request) {
        if (request.name() == null || request.name().isBlank()
                || request.venue() == null
                || request.startsAt() == null) {
            return Mono.error(new InvalidEventException(
                    "name, venue and startsAt are required"));
        }
        if (!request.startsAt().isAfter(clock.instant())) {
            return Mono.error(new InvalidEventException(
                    "An event must start in the future"));
        }
        return Mono.just(request);
    }

    private Mono<EventRequest> venueIsFree(EventRequest request) {
        return events.existsByVenueAndStartsAt(
                        request.venue(), request.startsAt())
                .flatMap(taken -> taken
                        ? Mono.error(new VenueTakenException(
                                request.venue()))
                        : Mono.just(request));
    }

    private static boolean moved(Event old, EventRequest next) {
        return !Objects.equals(old.venue(), next.venue())
                || !Objects.equals(old.startsAt(), next.startsAt());
    }

    private static EventDetails toDetails(
            Event e, java.util.List<String> freeSeats) {
        return new EventDetails(e.id(), e.name(), e.venue(),
                e.startsAt(), freeSeats);
    }
}
