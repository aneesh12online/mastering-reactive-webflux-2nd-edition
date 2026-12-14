package com.aneesh.data;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import reactor.test.StepVerifier;

/** Skipped automatically when Docker is not running. */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class PostgresTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    SeatReport report;

    @Test
    void theSameSqlRunsOnPostgres() {
        StepVerifier.create(report.availability(1))
                .expectNextCount(2)
                .verifyComplete();
    }
}
