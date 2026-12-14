package com.aneesh.seatflow.bookings;

import java.time.Instant;

import com.aneesh.seatflow.SeatFlowProperties;
import com.aneesh.seatflow.events.Seat;
import com.aneesh.seatflow.events.SeatFeed;
import com.aneesh.seatflow.events.SeatRepository;
import com.aneesh.seatflow.payments.PaymentClient;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

@Service
public class BookingService {

    private final SeatRepository seats;
    private final BookingRepository bookings;
    private final PaymentClient payments;
    private final SeatFeed feed;
    private final TransactionalOperator tx;
    private final SeatFlowProperties properties;

    public BookingService(SeatRepository seats,
            BookingRepository bookings, PaymentClient payments,
            SeatFeed feed, TransactionalOperator tx,
            SeatFlowProperties properties) {
        this.seats = seats;
        this.bookings = bookings;
        this.payments = payments;
        this.feed = feed;
        this.tx = tx;
        this.properties = properties;
    }

    /** Hold the seat, take payment, then confirm or release. */
    public Mono<Booking> book(String username, long seatId,
            String requestKey) {
        return bookings
                .findByUsernameAndRequestKey(username, requestKey)
                .switchIfEmpty(Mono.defer(() ->
                        hold(username, seatId, requestKey)
                                .flatMap(this::pay)));
    }

    public Flux<Booking> mine(String username) {
        return bookings.findByUsernameOrderById(username);
    }

    /** Step 1: a short transaction, with no remote call inside. */
    private Mono<Tuple2<Booking, Seat>> hold(String username,
            long seatId, String requestKey) {
        return seats.findById(seatId)
                .switchIfEmpty(Mono.error(() -> status(
                        HttpStatus.NOT_FOUND, "No such seat")))
                .filter(s -> Seat.AVAILABLE.equals(s.status()))
                .switchIfEmpty(Mono.error(() -> taken()))
                .flatMap(s -> seats.save(s.withStatus(Seat.HELD)))
                .flatMap(held -> bookings.save(new Booking(null,
                                seatId, username, requestKey,
                                Booking.PENDING, Instant.now()))
                        .map(booking -> Tuples.of(booking, held)))
                .as(tx::transactional)
                .onErrorMap(OptimisticLockingFailureException.class,
                        e -> taken())
                .doOnNext(pair -> feed.publish(pair.getT2()));
    }

    /** Step 2: the remote call, then step 3 to record it. */
    private Mono<Booking> pay(Tuple2<Booking, Seat> held) {
        Booking booking = held.getT1();
        var charge = new PaymentClient.Charge(
                booking.id(), held.getT2().price());
        return payments.charge(charge)
                .then(Mono.defer(() -> finish(booking,
                        Booking.CONFIRMED, Seat.BOOKED)))
                .onErrorResume(PaymentClient.RefusedException.class,
                        e -> finish(booking,
                                Booking.FAILED, Seat.AVAILABLE)
                                .then(Mono.error(status(
                                        HttpStatus.PAYMENT_REQUIRED,
                                        "Payment refused"))))
                // Outcome unknown: stay PENDING until it expires
                .onErrorResume(
                        e -> !(e instanceof ResponseStatusException),
                        e -> Mono.just(booking));
    }

    private Mono<Booking> finish(Booking booking,
            String bookingStatus, String seatStatus) {
        return seats.findById(booking.seatId())
                .flatMap(s -> seats.save(s.withStatus(seatStatus)))
                .flatMap(seat -> bookings
                        .save(booking.withStatus(bookingStatus))
                        .map(saved -> Tuples.of(saved, seat)))
                .as(tx::transactional)
                .doOnNext(pair -> feed.publish(pair.getT2()))
                .map(Tuple2::getT1);
    }

    /** Releases seats whose payment never completed. */
    @Scheduled(fixedDelayString = "PT1M")
    public Mono<Void> expireHolds() {
        Instant limit =
                Instant.now().minus(properties.holdTime());
        return bookings
                .findByStatusAndCreatedAtBefore(
                        Booking.PENDING, limit)
                .concatMap(b -> finish(
                        b, Booking.FAILED, Seat.AVAILABLE))
                .then();
    }

    private static ResponseStatusException taken() {
        return status(HttpStatus.CONFLICT, "Seat is taken");
    }

    private static ResponseStatusException status(
            HttpStatus code, String reason) {
        return new ResponseStatusException(code, reason);
    }
}
