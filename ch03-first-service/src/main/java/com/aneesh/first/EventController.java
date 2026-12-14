package com.aneesh.first;

import java.time.Duration;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/events")
public class EventController {

    public record Event(long id, String name, String venue) { }

    private final List<Event> events = List.of(
            new Event(1, "Reactive Summit", "Kochi"),
            new Event(2, "Spring Night", "Bengaluru"));

    @GetMapping
    public Flux<Event> all() {
        return Flux.fromIterable(events);
    }

    @GetMapping("/{id}")
    public Mono<Event> one(@PathVariable long id) {
        return all()
                .filter(event -> event.id() == id)
                .next();
    }

    @GetMapping(path = "/ticker",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> ticker() {
        return Flux.interval(Duration.ofSeconds(1))
                .map(n -> "tick " + n)
                .take(5);
    }

    @GetMapping("/thread")
    public Mono<String> thread() {
        return Mono.fromSupplier(
                () -> Thread.currentThread().getName());
    }
}
