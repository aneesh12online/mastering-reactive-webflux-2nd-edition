package com.aneesh.seatflow.events;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface EventRepository
        extends ReactiveCrudRepository<Event, Long> { }
