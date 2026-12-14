package com.aneesh.data;

import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface EventRepository
        extends ReactiveCrudRepository<Event, Long> {

    Flux<Event> findByVenueIgnoreCaseOrderByStartsAt(String venue);

    Flux<Event> findAllBy(Pageable page);

    Mono<Boolean> existsByName(String name);
}
