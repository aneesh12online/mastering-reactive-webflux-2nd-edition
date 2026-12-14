package com.aneesh.service;

import java.time.Instant;
import java.util.List;

/** What the API returns for one event. */
public record EventDetails(
        long id,
        String name,
        String venue,
        Instant startsAt,
        List<String> freeSeats) { }
