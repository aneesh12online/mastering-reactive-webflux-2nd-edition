package com.aneesh.web;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventStore store;

    public EventController(EventStore store) {
        this.store = store;
    }

    @GetMapping
    public Flux<Event> search(
            @RequestParam(defaultValue = "") String venue) {
        return store.findAll()
                .filter(e -> venue.isEmpty()
                        || e.venue().equalsIgnoreCase(venue));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Event>> one(@PathVariable long id) {
        return store.findById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Mono<ResponseEntity<Event>> create(
            @RequestBody Mono<Event> body) {
        return body
                .flatMap(store::save)
                .map(e -> ResponseEntity
                        .created(URI.create("/api/events/" + e.id()))
                        .body(e));
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<Event>> replace(
            @PathVariable long id, @RequestBody Event body) {
        var next = new Event(id, body.name(), body.venue());
        return store.findById(id)
                .flatMap(old -> store.save(next))
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> delete(@PathVariable long id) {
        return store.delete(id)
                .map(found -> ResponseEntity
                        .status(found ? HttpStatus.NO_CONTENT
                                : HttpStatus.NOT_FOUND)
                        .build());
    }
}
