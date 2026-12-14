package com.aneesh.resilience;

import java.time.Duration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import reactor.blockhound.BlockHound;
import reactor.blockhound.BlockingOperationError;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

class BlockingCallTest {

    @BeforeAll
    static void install() {
        BlockHound.install();
    }

    static String sleepy() {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
        return "done";
    }

    @Test
    void catchesASleepOnAComputeThread() {
        var bad = Mono.delay(Duration.ofMillis(1))
                .map(tick -> sleepy());

        StepVerifier.create(bad)
                .expectError(BlockingOperationError.class)
                .verify();
    }

    @Test
    void allowsItOnBoundedElastic() {
        var good = Mono.fromCallable(BlockingCallTest::sleepy)
                .subscribeOn(Schedulers.boundedElastic());

        StepVerifier.create(good)
                .expectNext("done")
                .verifyComplete();
    }
}
