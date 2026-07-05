package com.example.gymmembership.payment.idempotency;

import com.example.gymmembership.payment.dto.RecordPaymentRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Currency;

@RestController
@RequestMapping("/api/idempotent-payments")
public class IdempotentPaymentController {

    private final IdempotentPaymentService paymentService;

    public IdempotentPaymentController(IdempotentPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public PaymentReceipt recordPayment(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody RecordPaymentRequest request) {

        return paymentService.recordPayment(
                request.membershipId(),
                request.amount(),
                Currency.getInstance(request.currency()),
                idempotencyKey
        );
    }
}
