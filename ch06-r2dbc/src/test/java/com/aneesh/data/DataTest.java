package com.aneesh.data;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import reactor.test.StepVerifier;

@SpringBootTest
class DataTest {

    @Autowired
    EventRepository events;

    @Autowired
    SeatReport report;

    @Test
    void findsByVenueWhateverTheCase() {
        StepVerifier.create(events
                        .findByVenueIgnoreCaseOrderByStartsAt("KOCHI")
                        .map(Event::name))
                .expectNext("Reactive Summit")
                .verifyComplete();
    }

    @Test
    void pagesThroughEvents() {
        var second = PageRequest.of(1, 1, Sort.by("startsAt"));
        StepVerifier.create(events.findAllBy(second)
                        .map(Event::name))
                .expectNext("Spring Night")
                .verifyComplete();
    }

    @Test
    void countsFreeSeats() {
        StepVerifier.create(report.availability(2))
                .expectNext(new SeatReport.Availability(
                        1, "Reactive Summit", 2))
                .verifyComplete();
    }
}
