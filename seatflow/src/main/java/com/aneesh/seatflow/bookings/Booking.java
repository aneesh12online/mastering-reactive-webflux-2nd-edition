package com.aneesh.seatflow.bookings;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("bookings")
public record Booking(
        @Id Long id,
        Long seatId,
        String username,
        String requestKey,
        String status,
        Instant createdAt) {

    public static final String PENDING = "PENDING";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String FAILED = "FAILED";

    public Booking withStatus(String next) {
        return new Booking(id, seatId, username,
                requestKey, next, createdAt);
    }
}
