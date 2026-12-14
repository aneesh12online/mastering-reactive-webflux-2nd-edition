package com.aneesh.data;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.r2dbc.test.autoconfigure.DataR2dbcTest;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.transaction.reactive.TransactionalOperator;

import reactor.test.StepVerifier;

/** Loads repositories and the database, not the web layer. */
@DataR2dbcTest
@ImportAutoConfiguration(FlywayAutoConfiguration.class)
class RepositoryTest {

    @Autowired
    EventRepository events;

    @Autowired
    TransactionalOperator transactions;

    @Test
    void savesAndAssignsAnId() {
        var event = new Event(null, "Jazz", "Goa",
                Instant.parse("2030-01-01T10:00:00Z"));

        var saved = events.save(event)
                .flatMap(e -> events.findById(e.id()));

        StepVerifier.create(transactions.execute(status -> {
                    status.setRollbackOnly();
                    return saved;
                }))
                .expectNextMatches(e -> e.id() != null
                        && e.name().equals("Jazz"))
                .verifyComplete();
    }
}
