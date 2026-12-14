package com.aneesh.web;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** In-memory store. Chapter 6 replaces it with a database. */
@Repository
public class EventStore {

    private final Map<Long, Event> events = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public Flux<Event> findAll() {
        return Flux.defer(() -> Flux.fromIterable(events.values()));
    }

    public Mono<Event> findById(long id) {
        return Mono.justOrEmpty(events.get(id));
    }

    public Mono<Event> save(Event event) {
        return Mono.fromSupplier(() -> {
            long id = event.id() == null
                    ? ids.incrementAndGet()
                    : event.id();
            Event saved =
                    new Event(id, event.name(), event.venue());
            events.put(id, saved);
            return saved;
        });
    }

    public Mono<Boolean> delete(long id) {
        return Mono.fromSupplier(() -> events.remove(id) != null);
    }
}
