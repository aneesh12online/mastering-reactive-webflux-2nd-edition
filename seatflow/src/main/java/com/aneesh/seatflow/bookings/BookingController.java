package com.aneesh.seatflow.bookings;

import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    public record Request(long seatId) { }

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    public Mono<ResponseEntity<Booking>> book(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader("Idempotency-Key")
            @Size(max = 64) String key,
            @RequestBody Request request) {
        return service
                .book(jwt.getSubject(), request.seatId(), key)
                .map(b -> ResponseEntity
                        .status(statusOf(b))
                        .body(b));
    }

    /** A replayed request reports how the booking ended. */
    private static HttpStatus statusOf(Booking booking) {
        return switch (booking.status()) {
            case Booking.CONFIRMED -> HttpStatus.CREATED;
            case Booking.PENDING -> HttpStatus.ACCEPTED;
            default -> HttpStatus.PAYMENT_REQUIRED;
        };
    }

    @GetMapping
    public Flux<Booking> mine(@AuthenticationPrincipal Jwt jwt) {
        return service.mine(jwt.getSubject());
    }
}
