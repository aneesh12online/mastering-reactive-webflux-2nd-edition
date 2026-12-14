package com.aneesh.tx;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

public interface BookingRepository
        extends ReactiveCrudRepository<Booking, Long> {

    Mono<Booking> findByRequestKey(String requestKey);
}
