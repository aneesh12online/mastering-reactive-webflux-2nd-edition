package com.aneesh.observe;

import java.time.Duration;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.ObservationRegistry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.observability.micrometer.Micrometer;
import reactor.core.publisher.Mono;

@RestController
public class QuoteController {

    private static final Logger log =
            LoggerFactory.getLogger(QuoteController.class);

    private final Counter quotes;
    private final ObservationRegistry observations;

    public QuoteController(MeterRegistry meters,
            ObservationRegistry observations) {
        this.quotes = meters.counter("seatflow.quotes");
        this.observations = observations;
    }

    @GetMapping("/api/quotes/{seat}")
    public Mono<String> quote(@PathVariable String seat) {
        return Mono.delay(Duration.ofMillis(10))
                .map(tick -> {
                    log.info("quoting seat {}", seat);
                    quotes.increment();
                    return MDC.get(CorrelationFilter.KEY);
                })
                .name("seatflow.quote")
                .tap(Micrometer.observation(observations));
    }
}
