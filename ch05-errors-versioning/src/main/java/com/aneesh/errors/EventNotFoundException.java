package com.aneesh.errors;

public class EventNotFoundException extends RuntimeException {

    private final long id;

    public EventNotFoundException(long id) {
        super("Event " + id + " does not exist");
        this.id = id;
    }

    public long id() {
        return id;
    }
}
