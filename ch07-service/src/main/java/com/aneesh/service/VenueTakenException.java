package com.aneesh.service;

public class VenueTakenException extends RuntimeException {

    public VenueTakenException(String venue) {
        super(venue + " is already booked at that time");
    }
}
