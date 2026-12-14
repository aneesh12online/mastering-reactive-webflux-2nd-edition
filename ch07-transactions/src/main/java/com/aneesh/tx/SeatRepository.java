package com.aneesh.tx;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface SeatRepository
        extends ReactiveCrudRepository<Seat, Long> { }
