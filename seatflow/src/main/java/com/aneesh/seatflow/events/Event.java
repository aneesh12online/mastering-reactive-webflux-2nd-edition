package com.aneesh.seatflow.events;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("events")
public record Event(
        @Id Long id,
        String name,
        String venue,
        Instant startsAt) { }
