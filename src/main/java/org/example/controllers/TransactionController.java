package org.example.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.example.dto.records.CardPayment;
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

    private final AccountService accService;
    private final TransactionService txService;

    public TransactionController(AccountService accService, TransactionService txService) {
        this.accService = accService;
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

    /*

    @PostMapping("/find")
    public ResponseEntity<?> findTransaction(@RequestBody FindTransactionRequest request) {

        FindTransactionResponse requestResponse =
                accService.getTransaction(request.getAccountNumber(), request.getTransactionId());

        return ResponseEntity.status(HttpStatus.OK).body(requestResponse);
    }

    @PostMapping("/find/history")
    public ResponseEntity<?> accountTransactionHistory(@RequestBody CreateAccountRequest.AccRequest request) {

        List<FindTransactionResponse> requestResponseList = accService.getAccountTransactions(request.getAccountNumber());

        return ResponseEntity.status(HttpStatus.OK).body(requestResponseList);
    }


    @PostMapping("/find/date")
    public ResponseEntity<?> transactionsByDateList(
            @RequestBody FindTransactionRequest request) {

        List<FindTransactionResponse> transactionsByDateList =
                accService.searchTransactionsByDate(request.getAccountNumber(), request.getDate());

        return ResponseEntity.status(HttpStatus.OK).body(transactionsByDateList);
    }

    @PostMapping("/find/deposit")
    public ResponseEntity<?> depositList(@RequestBody FindTransactionRequest request) {

        List<FindTransactionResponse> depositList = accService.depositList(request.getAccountNumber());

        return ResponseEntity.status(HttpStatus.OK).body(depositList); // Status 200
    }

    @PostMapping("/find/withdraws")
    public ResponseEntity<?> withdrawList(@RequestBody FindTransactionRequest request) {

        List<FindTransactionResponse> withdrawList = accService.withdrawList(request.getAccountNumber());

        return ResponseEntity.status(HttpStatus.OK).body(withdrawList); // Status 200
    }

     */

}
