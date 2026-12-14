package com.aneesh.seatflow.events;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Flux;

public interface SeatRepository
        extends ReactiveCrudRepository<Seat, Long> {

    Flux<Seat> findByEventIdOrderByLabel(Long eventId);
}
