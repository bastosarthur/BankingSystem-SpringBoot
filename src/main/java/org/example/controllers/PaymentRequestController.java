package org.example.controllers;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.*;
import org.example.dto.requests.ConfirmPayRequest;
import org.example.dto.responses.PaymentRequestResponse;
import org.example.dto.requests.NewPaymentRequest;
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
    public ResponseEntity<PaymentRequestResponse> newPaymentRequest(
            @PathVariable @Min(value = 10000000) Long id,
            @Valid @RequestBody NewPaymentRequest request) {

        PaymentRequestResponse response = reqService.newPaymentRequest(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{accountNumber}/confirm")
    public ResponseEntity<PaymentRequestResponse> completePaymentRequest(
            @PathVariable @Min(value = 10000000) Long accountNumber,
            @Valid @RequestBody ConfirmPayRequest request) {

        PaymentRequestResponse response = reqService.completePaymentRequest(accountNumber, request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
