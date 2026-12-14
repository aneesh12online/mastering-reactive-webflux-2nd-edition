package com.aneesh.jwt;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/api/bookings")
    public Flux<BookingService.Booking> all() {
        return service.all();
    }

    @GetMapping("/api/bookings/{id}")
    public Mono<BookingService.Booking> one(@PathVariable long id) {
        return service.find(id);
    }
}
