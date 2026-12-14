package com.aneesh.nosql;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import reactor.core.publisher.Flux;

public interface ReviewRepository
        extends ReactiveMongoRepository<Review, String> {

    Flux<Review> findByEventIdOrderByCreatedAtDesc(long eventId);
}
