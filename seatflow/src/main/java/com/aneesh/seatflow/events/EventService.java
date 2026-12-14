package com.aneesh.seatflow.events;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class EventService {

    private final EventRepository events;
    private final SeatRepository seats;

    public EventService(EventRepository events,
            SeatRepository seats) {
        this.events = events;
        this.seats = seats;
    }

    public Flux<Event> events() {
        return events.findAll();
    }

    public Flux<Seat> seats(long eventId) {
        return seats.findByEventIdOrderByLabel(eventId);
    }

    /** The event and its seats are saved together or not at all. */
    @Transactional
    public Mono<Event> create(EventController.NewEvent request) {
        var event = new Event(null, request.name(),
                request.venue(), request.startsAt());
        return events.save(event)
                .flatMap(saved -> Flux.fromIterable(request.seats())
                        .map(s -> new Seat(null, saved.id(),
                                s.label(), s.price(),
                                Seat.AVAILABLE, null))
                        .concatMap(seats::save)
                        .then(Mono.just(saved)));
    }
}
