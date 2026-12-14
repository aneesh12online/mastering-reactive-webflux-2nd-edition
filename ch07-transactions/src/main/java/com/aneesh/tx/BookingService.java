package com.aneesh.tx;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;

import reactor.core.publisher.Mono;

@Service
public class BookingService {

    private final SeatRepository seats;
    private final BookingRepository bookings;
    private final TransactionalOperator tx;

    public BookingService(SeatRepository seats,
            BookingRepository bookings, TransactionalOperator tx) {
        this.seats = seats;
        this.bookings = bookings;
        this.tx = tx;
    }

    /** The same request key always gives the same booking. */
    public Mono<Booking> book(long seatId, String customer,
            String requestKey) {
        return bookings.findByRequestKey(requestKey)
                .switchIfEmpty(Mono.defer(() ->
                        reserve(seatId, customer, requestKey)));
    }

    private Mono<Booking> reserve(long seatId, String customer,
            String requestKey) {
        return seats.findById(seatId)
                .filter(Seat::free)
                .switchIfEmpty(Mono.error(
                        () -> new SeatTakenException(seatId)))
                .flatMap(seat -> seats.save(seat.booked()))
                .then(Mono.defer(() -> bookings.save(new Booking(
                        null, seatId, customer, requestKey))))
                .as(tx::transactional)
                .onErrorMap(OptimisticLockingFailureException.class,
                        e -> new SeatTakenException(seatId));
    }
}
