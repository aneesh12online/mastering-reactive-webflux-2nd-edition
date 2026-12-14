package com.aneesh.clients;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import reactor.core.publisher.Mono;

/** Spring writes the implementation of this interface. */
@HttpExchange("/payments")
public interface PaymentClient {

    record Charge(String bookingId, int amount) { }

    @PostExchange
    Mono<Payment> charge(@RequestBody Charge charge);

    @GetExchange("/{bookingId}")
    Mono<Payment> status(@PathVariable String bookingId);
}
