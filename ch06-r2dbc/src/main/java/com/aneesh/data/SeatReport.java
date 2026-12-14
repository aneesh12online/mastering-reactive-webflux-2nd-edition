package com.aneesh.data;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Flux;

/** SQL that derived queries cannot express. */
@Repository
public class SeatReport {

    public record Availability(long eventId, String name,
            long free) { }

    private final DatabaseClient db;

    public SeatReport(DatabaseClient db) {
        this.db = db;
    }

    public Flux<Availability> availability(int minimumFree) {
        return db.sql("""
                        SELECT e.id, e.name, COUNT(s.id) AS free
                        FROM events e
                        JOIN seats s ON s.event_id = e.id
                        WHERE s.status = 'AVAILABLE'
                        GROUP BY e.id, e.name
                        HAVING COUNT(s.id) >= :minimum
                        ORDER BY e.id
                        """)
                .bind("minimum", minimumFree)
                .map((row, meta) -> new Availability(
                        row.get("id", Long.class),
                        row.get("name", String.class),
                        row.get("free", Long.class)))
                .all();
    }
}
