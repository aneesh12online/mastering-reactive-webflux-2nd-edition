package com.aneesh.errors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;

/** One resource, two shapes, chosen by the API-Version header. */
@RestController
@RequestMapping("/api/seats")
public class SeatController {

    public record SeatV1(String label, int price) { }

    public record SeatV2(String label, Money price) { }

    public record Money(int amount, String currency) { }

    @GetMapping(version = "1")
    public Flux<SeatV1> seatsV1() {
        return Flux.just(new SeatV1("A1", 900));
    }

    @GetMapping(version = "2")
    public Flux<SeatV2> seatsV2() {
        return Flux.just(
                new SeatV2("A1", new Money(900, "INR")));
    }
}
