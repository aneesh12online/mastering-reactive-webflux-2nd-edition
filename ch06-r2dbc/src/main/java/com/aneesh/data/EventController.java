package com.aneesh.data;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
public class EventController {

    private final EventRepository events;
    private final SeatReport report;

    public EventController(EventRepository events,
            SeatReport report) {
        this.events = events;
        this.report = report;
    }

    @GetMapping("/api/events")
    public Flux<Event> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var sorted = PageRequest.of(page, Math.min(size, 100),
                Sort.by("startsAt", "id"));
        return events.findAllBy(sorted);
    }

    @PostMapping("/api/events")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Event> create(@RequestBody Event event) {
        return events.save(new Event(null, event.name(),
                event.venue(), event.startsAt()));
    }

    @GetMapping("/api/availability")
    public Flux<SeatReport.Availability> availability(
            @RequestParam(defaultValue = "1") int min) {
        return report.availability(min);
    }
}
