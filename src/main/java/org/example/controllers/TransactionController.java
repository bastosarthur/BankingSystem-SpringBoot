package org.example.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.example.dto.requests.CardPayment;
import org.example.dto.requests.*;
import org.example.dto.responses.*;
import org.example.services.AccountService;
import org.example.services.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService txService;

    public TransactionController(TransactionService txService) {
        this.txService = txService;
    }


    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @PathVariable @Min(value = 10000000) Long accountNumber,
            @Valid @RequestBody DepositRequest request) {

        TransactionResponse response = txService.deposit(accountNumber, request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }


    @PostMapping("/{accountNumber}/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @PathVariable @Min(value = 10000000) Long accountNumber,
            @Valid @RequestBody WithdrawRequest request) {

        TransactionResponse response = txService.withdraw(accountNumber, request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/{accountNumber}/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            @PathVariable @Min(value = 10000000) Long accountNumber,
            @Valid @RequestBody TransferRequest request) {

        TransactionResponse response = txService.transfer(accountNumber, request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/{accountNumber}/cardpayment")
    public ResponseEntity<TransactionResponse> cardPayment(
            @PathVariable @Min(value = 10000000) Long accountNumber,
            @Valid @RequestBody CardPayment request) {

        TransactionResponse response = txService.newCardPayment(accountNumber, request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
