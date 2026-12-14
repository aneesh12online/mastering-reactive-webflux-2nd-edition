package com.aneesh.service;

import java.time.Instant;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

public interface EventRepository
        extends ReactiveCrudRepository<Event, Long> {

    Mono<Boolean> existsByVenueAndStartsAt(
            String venue, Instant startsAt);
}
