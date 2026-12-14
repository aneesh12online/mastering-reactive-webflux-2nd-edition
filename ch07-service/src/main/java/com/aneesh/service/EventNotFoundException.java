package com.aneesh.service;

public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(long id) {
        super("No event " + id);
    }
}
