package com.aneesh.nosql;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.query.Criteria.where;

import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Mono;

/** An aggregation that a method name cannot express. */
@Repository
public class RatingReport {

    public record Rating(double average, long count) { }

    private final ReactiveMongoTemplate mongo;

    public RatingReport(ReactiveMongoTemplate mongo) {
        this.mongo = mongo;
    }

    public Mono<Rating> forEvent(long eventId) {
        var pipeline = newAggregation(
                match(where("eventId").is(eventId)),
                group().avg("rating").as("average")
                        .count().as("count"));
        return mongo.aggregate(pipeline, Review.class, Rating.class)
                .next()
                .defaultIfEmpty(new Rating(0, 0));
    }
}
