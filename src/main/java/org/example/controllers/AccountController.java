package org.example.controllers;

import jakarta.validation.Valid;
import org.example.dto.requests.*;
import org.example.dto.responses.*;
import org.example.services.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accService;

    public AccountController(AccountService accService) {
        this.accService = accService;
    }

    @PostMapping("/register")
    public ResponseEntity<AccountCreationResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {

        AccountCreationResponse response = accService.createAccount(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> accountLogin(@Valid @RequestBody LoginRequest request) {

        LoginResponse response = accService.accountLogin(request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /*

    @PostMapping("/balance")
    public ResponseEntity<?> getBalance(@RequestBody org.example.dto.requests.CreateAccountRequest.AccRequest request) {

        BigDecimal balance = accService.getBalance(request.getAccountNumber());

        return ResponseEntity.status(HttpStatus.OK).body(balance);
    }

    @GetMapping
    public ResponseEntity<?> getAccountsByBalance(@RequestParam BigDecimal balance) {

        List<AccountResponse> accList = accService.accountsByBalance(balance);

        return ResponseEntity.status(HttpStatus.OK).body(accList);
    }

     */
}
