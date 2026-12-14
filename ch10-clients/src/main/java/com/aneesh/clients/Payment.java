package com.aneesh.clients;

public record Payment(String bookingId, int amount,
        String status) { }
