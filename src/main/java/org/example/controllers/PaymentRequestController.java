package org.example.controllers;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.*;
import org.example.clients.PayRequestWebHookClient;
import org.example.dto.records.NewPaymentRequest;
import org.example.dto.records.PaymentWebHookUpdate;
import org.example.services.PaymentRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/api/payments")
public class PaymentRequestController {

    private final PaymentRequestService reqService;

    public PaymentRequestController(PaymentRequestService reqService) {
        this.reqService = reqService;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("PaymentRequestController has been initialized successfully.");
    }

    /*
    @PostMapping
    public ResponseEntity<?> receivePayRequest(@Valid @RequestBody PayRequestWebHookClient request) {

    }
     */

    @PostMapping("/{id}/new")
    public ResponseEntity<PaymentWebHookUpdate> newPaymentRequest(
            @PathVariable @Min(value = 10000000) Long id,
            @Valid @RequestBody NewPaymentRequest request) {

        PaymentWebHookUpdate response = reqService.newPaymentRequest(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
