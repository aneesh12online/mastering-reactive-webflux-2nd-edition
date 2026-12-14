package com.aneesh.nosql;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("reviews")
public record Review(
        @Id String id,
        long eventId,
        String author,
        int rating,
        String text,
        Instant createdAt) { }
