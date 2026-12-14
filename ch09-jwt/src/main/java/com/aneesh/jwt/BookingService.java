package com.aneesh.jwt;

import java.util.Map;

import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class BookingService {

    public record Booking(long id, String owner, String seat) { }

    private final Map<Long, Booking> bookings = Map.of(
            1L, new Booking(1, "asha", "A1"),
            2L, new Booking(2, "ravi", "A2"));

    /** Owners see their own booking; admins see any. */
    @PostAuthorize("returnObject.owner == authentication.name"
            + " or hasRole('ADMIN')")
    public Mono<Booking> find(long id) {
        return Mono.justOrEmpty(bookings.get(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Flux<Booking> all() {
        return Flux.fromIterable(bookings.values());
    }
}
