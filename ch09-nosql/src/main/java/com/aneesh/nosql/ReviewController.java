package com.aneesh.nosql;

import java.time.Instant;

import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/events/{eventId}")
public class ReviewController {

    public record NewReview(String author, int rating, String text) { }

    private final ReviewRepository reviews;
    private final RatingCache ratings;

    public ReviewController(ReviewRepository reviews,
            RatingCache ratings) {
        this.reviews = reviews;
        this.ratings = ratings;
    }

    @GetMapping("/reviews")
    public Flux<Review> list(@PathVariable long eventId) {
        return reviews.findByEventIdOrderByCreatedAtDesc(eventId);
    }

    @PostMapping("/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Review> add(@PathVariable long eventId,
            @RequestBody NewReview body) {
        var review = new Review(null, eventId, body.author(),
                body.rating(), body.text(), Instant.now());
        return reviews.save(review)
                .delayUntil(saved -> ratings.evict(eventId));
    }

    @GetMapping("/rating")
    public Mono<Double> rating(@PathVariable long eventId) {
        return ratings.average(eventId);
    }
}
