package com.aneesh.service;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("seats")
public record Seat(
        @Id Long id,
        Long eventId,
        String label,
        String status) {

    boolean isFree() {
        return "AVAILABLE".equals(status);
    }
}
