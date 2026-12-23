package org.example.controllers;


import jakarta.validation.constraints.Min;
import org.example.dto.responses.TransactionResponse;
import org.example.enums.TransactionType;
import org.example.services.TransactionQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@Validated
@RequestMapping("/transactions")
public class TransactionQueryController {

    private final TransactionQueryService queryService;

    public TransactionQueryController(TransactionQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/{accountNumber}/{transactionId}")
    public ResponseEntity<TransactionResponse> findTransaction(
            @PathVariable @Min(value = 10000000) Long accountNumber,
            @PathVariable @Min(value = 100000000000L) Long transactionId) {

        TransactionResponse response = queryService.findTransaction(accountNumber, transactionId);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<List<TransactionResponse>> accountTxHistory(
            @PathVariable @Min(value = 10000000) Long accountNumber) {

        List<TransactionResponse> responseList = queryService.accountTxHistory(accountNumber);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping(value = "/{accountNumber}", params = "date")
    public ResponseEntity<List<TransactionResponse>> accountTxByDate(
            @PathVariable @Min(value = 10000000) Long accountNumber,
            @RequestParam LocalDate date) {

        List<TransactionResponse> responseList = queryService.accountTxByDate(accountNumber, date);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping(value = "/{accountNumber}", params = "type")
    public ResponseEntity<List<TransactionResponse>> accountTxByType(
            @PathVariable @Min(value = 10000000) Long accountNumber,
            @RequestParam TransactionType type) {

        List<TransactionResponse> responseList = queryService.accountTxByType(accountNumber, type);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }
}
