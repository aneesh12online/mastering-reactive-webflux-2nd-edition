package com.aneesh.errors;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final Map<Long, Event> events = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Event> create(
            @Valid @RequestBody Mono<EventRequest> body) {
        return body.map(r -> {
            var event = new Event(ids.incrementAndGet(),
                    r.name(), r.venue(), r.capacity());
            events.put(event.id(), event);
            return event;
        });
    }

    @GetMapping("/{id}")
    public Mono<Event> one(@PathVariable long id) {
        return Mono.justOrEmpty(events.get(id))
                .switchIfEmpty(Mono.error(
                        () -> new EventNotFoundException(id)));
    }
}
