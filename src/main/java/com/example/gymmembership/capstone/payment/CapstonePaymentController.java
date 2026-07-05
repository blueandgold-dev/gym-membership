package com.example.gymmembership.capstone.payment;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/capstone/payments")
public class CapstonePaymentController {

    private final CapstonePaymentService paymentService;

    public CapstonePaymentController(CapstonePaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Record the initial payment for a membership")
    @PostMapping("/initial")
    public ResponseEntity<CapstonePaymentDto> recordInitialPayment(@Valid @RequestBody RecordInitialPaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.recordInitialPayment(request));
    }
}
