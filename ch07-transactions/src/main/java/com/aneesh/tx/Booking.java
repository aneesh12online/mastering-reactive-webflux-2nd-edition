package com.aneesh.tx;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("bookings")
public record Booking(
        @Id Long id,
        Long seatId,
        String customer,
        String requestKey) { }
