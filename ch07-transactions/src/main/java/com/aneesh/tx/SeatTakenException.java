package com.aneesh.tx;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class SeatTakenException extends ResponseStatusException {

    public SeatTakenException(long seatId) {
        super(HttpStatus.CONFLICT, "Seat " + seatId + " is taken");
    }
}
