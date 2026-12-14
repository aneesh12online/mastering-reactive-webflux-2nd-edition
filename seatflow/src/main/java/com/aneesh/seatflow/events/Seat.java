package com.aneesh.seatflow.events;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

@Table("seats")
public record Seat(
        @Id Long id,
        Long eventId,
        String label,
        int price,
        String status,
        @Version Long version) {

    public static final String AVAILABLE = "AVAILABLE";
    public static final String HELD = "HELD";
    public static final String BOOKED = "BOOKED";

    public Seat withStatus(String next) {
        return new Seat(
                id, eventId, label, price, next, version);
    }
}
