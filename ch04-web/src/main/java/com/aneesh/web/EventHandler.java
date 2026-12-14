package com.aneesh.web;

import java.net.URI;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import reactor.core.publisher.Mono;

@Component
public class EventHandler {

    private final EventStore store;

    public EventHandler(EventStore store) {
        this.store = store;
    }

    public Mono<ServerResponse> list(ServerRequest request) {
        return ServerResponse.ok()
                .body(store.findAll(), Event.class);
    }

    public Mono<ServerResponse> one(ServerRequest request) {
        long id = Long.parseLong(request.pathVariable("id"));
        return store.findById(id)
                .flatMap(e -> ServerResponse.ok().bodyValue(e))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(Event.class)
                .flatMap(store::save)
                .flatMap(e -> ServerResponse
                        .created(URI.create("/fn/events/" + e.id()))
                        .bodyValue(e));
    }

    /** Newline-delimited JSON, flushed one object at a time. */
    public Mono<ServerResponse> stream(ServerRequest request) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_NDJSON)
                .body(store.findAll(), Event.class);
    }
}
