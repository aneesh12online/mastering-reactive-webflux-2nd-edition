package com.aneesh.tx;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

@Table("seats")
public record Seat(
        @Id Long id,
        String label,
        String status,
        @Version Long version) {

    public boolean free() {
        return "AVAILABLE".equals(status);
    }

    public Seat booked() {
        return new Seat(id, label, "BOOKED", version);
    }
}
