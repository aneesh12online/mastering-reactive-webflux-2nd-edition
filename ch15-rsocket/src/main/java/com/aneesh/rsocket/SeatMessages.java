package com.aneesh.rsocket;

public final class SeatMessages {

    public record Seat(long eventId, String label, boolean free) { }

    public record Problem(String message) { }

    private SeatMessages() { }
}
