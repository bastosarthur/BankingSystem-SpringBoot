package org.example.controllers;

import jakarta.validation.constraints.*;
import org.example.dto.requests.*;
import org.example.dto.requests.CreateAccountRequest;
import org.example.dto.responses.FindTransactionResponse;
import org.example.dto.responses.TransactionResponse;
import org.example.services.AccountService;
import org.example.services.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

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
            @RequestBody DepositRequest request) {

        TransactionResponse response = txService.deposit(accountNumber, request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /*

    @PutMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody WithdrawRequest request) {

        int transactionId = accService.withdraw(request.getAccountNumber(), request.getAmount());

        return ResponseEntity.status(HttpStatus.OK).body(transactionId);
    }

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

    @PutMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransferRequest request) {

        int transferId = accService.transfer(
                request.getSenderAccount(),
                request.getRecipientAccount(),
                request.getAmount());

        return ResponseEntity.status(HttpStatus.OK).body(transferId);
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
