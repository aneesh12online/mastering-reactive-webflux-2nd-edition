package com.aneesh.clients;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
public class PaymentController {

    private final PaymentClient payments;
    private final PaymentGateway gateway;

    public PaymentController(PaymentClient payments,
            PaymentGateway gateway) {
        this.payments = payments;
        this.gateway = gateway;
    }

    @GetMapping("/api/bookings/{id}/payment")
    public Mono<Payment> status(@PathVariable String id,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {
        return payments.status(id)
                .contextWrite(context -> context.put(
                        HttpHeaders.AUTHORIZATION, token));
    }

    @PostMapping("/api/charges")
    public Mono<Payment> charge(
            @RequestBody PaymentClient.Charge charge) {
        return gateway.charge(charge.bookingId(), charge.amount());
    }
}
