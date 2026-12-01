package org.example.controllers;

import org.example.dto.AccRequest;
import org.example.services.AccountService;
import org.example.dto.AccResponse;
import org.example.dto.CreateAccountRequest;
import org.example.dto.LoginRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accService;

    public AccountController(AccountService accService) {
        this.accService = accService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> createAccount(@RequestBody CreateAccountRequest createAccRequest) {

        int AccountNumber = accService.createAccount(createAccRequest.getCpf(), createAccRequest.getPassword());

        return ResponseEntity.status(HttpStatus.CREATED).body(AccountNumber);
    }

    @PostMapping("/login")
    public ResponseEntity<?> accountLogin(@RequestBody LoginRequest request) {

        AccResponse accResponse = accService.accountLogin(request.getAccountNumber(), request.getPassword());

        return ResponseEntity.status(HttpStatus.OK).body(accResponse);
    }

    @PostMapping("/balance")
    public ResponseEntity<?> getBalance(@RequestBody AccRequest request) {

        BigDecimal balance = accService.getBalance(request.getAccountNumber());

        return ResponseEntity.status(HttpStatus.OK).body(balance);
    }

    @GetMapping
    public ResponseEntity<?> getAccountsByBalance(@RequestParam BigDecimal balance) {

        List<AccResponse> accList = accService.accountsByBalance(balance);

        return ResponseEntity.status(HttpStatus.OK).body(accList);
    }
}
