package com.aneesh.nosql;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import reactor.test.StepVerifier;

/** Real MongoDB and Redis. Skipped when Docker is not running. */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class NosqlTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongo = new MongoDBContainer("mongo:8");

    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis =
            new GenericContainer<>("redis:8-alpine")
                    .withExposedPorts(6379);

    @Autowired
    ReviewRepository reviews;

    @Autowired
    RatingReport report;

    @Autowired
    RatingCache cache;

    @Autowired
    SeatHolds holds;

    @Autowired
    SeatNews news;

    @Test
    void averagesAndCachesRatings() {
        var work = reviews.save(review(1, 4))
                .then(reviews.save(review(1, 5)))
                .then(report.forEvent(1));

        StepVerifier.create(work)
                .expectNext(new RatingReport.Rating(4.5, 2))
                .verifyComplete();

        StepVerifier.create(cache.average(1))
                .expectNext(4.5)
                .verifyComplete();
    }

    @Test
    void onlyOneCustomerHoldsASeat() {
        var ttl = Duration.ofMinutes(5);

        StepVerifier.create(holds.hold(1, "A1", "asha", ttl))
                .expectNext(true)
                .verifyComplete();
        StepVerifier.create(holds.hold(1, "A1", "ravi", ttl))
                .expectNext(false)
                .verifyComplete();
        StepVerifier.create(holds.release(1, "A1", "ravi"))
                .expectNext(false)
                .verifyComplete();
        StepVerifier.create(holds.release(1, "A1", "asha"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void newsReachesASubscriber() {
        var heard = news.listen()
                .flatMap(messages -> messages.next()
                        .mergeWith(news.publish("A1 sold")
                                .then(reactor.core.publisher.Mono
                                        .empty()))
                        .next());

        StepVerifier.create(heard)
                .expectNext("A1 sold")
                .expectComplete()
                .verify(Duration.ofSeconds(10));
    }

    private static Review review(long eventId, int rating) {
        return new Review(null, eventId, "asha", rating, "Good",
                Instant.now());
    }
}
