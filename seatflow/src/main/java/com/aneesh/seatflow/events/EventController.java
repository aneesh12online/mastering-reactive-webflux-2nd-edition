package com.aneesh.seatflow.events;

import java.time.Instant;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/events")
public class EventController {

    public record NewSeat(
            @NotBlank String label, @Min(1) int price) { }

    public record NewEvent(
            @NotBlank String name,
            @NotBlank String venue,
            @Future Instant startsAt,
            @NotEmpty List<@Valid NewSeat> seats) { }

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping
    public Flux<Event> list() {
        return service.events();
    }

    @GetMapping("/{id}/seats")
    public Flux<Seat> seats(@PathVariable long id) {
        return service.seats(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<Event> create(
            @Valid @RequestBody NewEvent request) {
        return service.create(request);
    }
}
