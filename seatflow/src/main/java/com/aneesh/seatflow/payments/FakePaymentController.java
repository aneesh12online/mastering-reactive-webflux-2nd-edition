package com.aneesh.seatflow.payments;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Stands in for a payment provider on your own machine. */
@RestController
@ConditionalOnBooleanProperty("seatflow.fake-payments")
public class FakePaymentController {

    @PostMapping("/fake/payments")
    public ResponseEntity<Void> pay(
            @RequestBody PaymentClient.Charge charge) {
        // Amounts over 5000 are refused, to try the failure path
        return ResponseEntity.status(charge.amount() > 5000
                        ? HttpStatus.PAYMENT_REQUIRED
                        : HttpStatus.OK)
                .build();
    }
}
