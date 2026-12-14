package com.aneesh.tx;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@SpringBootTest
class BookingTest {

    @Autowired
    BookingService service;

    @Autowired
    SeatRepository seats;

    @Test
    void onlyOneOfTenCustomersGetsTheSeat() {
        var winners = Flux.range(1, 10)
                .flatMap(n -> service
                        .book(1, "user" + n, "key-" + n)
                        .map(b -> true)
                        .onErrorResume(SeatTakenException.class,
                                e -> Mono.just(false)), 10)
                .filter(won -> won)
                .count();

        StepVerifier.create(winners)
                .expectNext(1L)
                .verifyComplete();
    }

    @Test
    void repeatingARequestReturnsTheSameBooking() {
        Booking first = service.book(2, "asha", "k-1").block();
        Booking again = service.book(2, "asha", "k-1").block();
        assertThat(again.id()).isEqualTo(first.id());
    }

    @Test
    void aFailedInsertAlsoUndoesTheSeatUpdate() {
        // 41 characters: too long for the customer column
        String tooLong = "x".repeat(41);

        StepVerifier.create(service.book(3, tooLong, "k-3"))
                .expectError()
                .verify();

        StepVerifier.create(seats.findById(3L).map(Seat::free))
                .expectNext(true)
                .verifyComplete();
    }
}
