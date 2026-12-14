package com.aneesh.seatflow.bookings;

import java.time.Instant;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BookingRepository
        extends ReactiveCrudRepository<Booking, Long> {

    Mono<Booking> findByUsernameAndRequestKey(
            String username, String requestKey);

    Flux<Booking> findByUsernameOrderById(String username);

    Flux<Booking> findByStatusAndCreatedAtBefore(
            String status, Instant before);
}
