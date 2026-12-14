package com.aneesh.tx;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
public class BookingController {

    public record Request(long seatId, String customer) { }

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping("/api/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Booking> book(
            @RequestHeader("Idempotency-Key") String key,
            @RequestBody Request request) {
        return service.book(
                request.seatId(), request.customer(), key);
    }
}
