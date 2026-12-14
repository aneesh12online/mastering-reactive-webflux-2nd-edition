package com.aneesh.service;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

/** Translates between HTTP and the service, nothing more. */
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Mono<EventDetails> one(@PathVariable long id) {
        return service.details(id);
    }

    @PostMapping
    public Mono<ResponseEntity<Event>> create(
            @RequestBody EventRequest body) {
        return service.create(body)
                .map(e -> ResponseEntity
                        .created(URI.create("/api/events/" + e.id()))
                        .body(e));
    }

    @PutMapping("/{id}")
    public Mono<Event> update(@PathVariable long id,
            @RequestBody EventRequest body) {
        return service.update(id, body);
    }
}
