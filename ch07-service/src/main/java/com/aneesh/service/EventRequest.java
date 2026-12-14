package com.aneesh.service;

import java.time.Instant;

/** What a caller may set. The id is never taken from the body. */
public record EventRequest(
        String name,
        String venue,
        Instant startsAt) { }
