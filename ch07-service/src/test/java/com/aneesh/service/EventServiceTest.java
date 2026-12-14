package com.aneesh.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.test.publisher.PublisherProbe;

/** No Spring and no database: only the rules. */
class EventServiceTest {

    private static final Instant NOW =
            Instant.parse("2027-01-01T00:00:00Z");
    private static final Instant LATER =
            Instant.parse("2027-06-01T18:00:00Z");

    private final EventRepository events =
            mock(EventRepository.class);
    private final SeatRepository seats = mock(SeatRepository.class);
    private final EventService service = new EventService(
            events, seats, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void detailsListOnlyFreeSeats() {
        when(events.findById(1L)).thenReturn(Mono.just(
                new Event(1L, "Summit", "Kochi", LATER)));
        when(seats.findByEventIdOrderByLabel(1)).thenReturn(Flux.just(
                new Seat(1L, 1L, "A1", "AVAILABLE"),
                new Seat(2L, 1L, "A2", "BOOKED")));

        StepVerifier.create(service.details(1))
                .expectNext(new EventDetails(1, "Summit", "Kochi",
                        LATER, List.of("A1")))
                .verifyComplete();
    }

    @Test
    void aTakenVenueNeverReachesSave() {
        PublisherProbe<Event> save = PublisherProbe.empty();
        when(events.existsByVenueAndStartsAt("Kochi", LATER))
                .thenReturn(Mono.just(true));
        when(events.save(any())).thenReturn(save.mono());

        var request = new EventRequest("Jazz", "Kochi", LATER);
        StepVerifier.create(service.create(request))
                .expectError(VenueTakenException.class)
                .verify();

        save.assertWasNotSubscribed();
    }

    @Test
    void thePastIsRefused() {
        var request = new EventRequest("Jazz", "Goa",
                NOW.minusSeconds(1));

        StepVerifier.create(service.create(request))
                .expectError(InvalidEventException.class)
                .verify();
    }
}
