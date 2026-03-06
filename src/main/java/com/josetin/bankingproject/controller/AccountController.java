package com.josetin.bankingproject.controller;

import com.josetin.bankingproject.dto.request.CreateAccountRequest;
import com.josetin.bankingproject.dto.request.DepositRequest;
import com.josetin.bankingproject.dto.request.TransferRequest;
import com.josetin.bankingproject.dto.request.WithdrawRequest;
import com.josetin.bankingproject.dto.response.AccountResponse;
import com.josetin.bankingproject.dto.response.TransactionResponse;
import com.josetin.bankingproject.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest request){
        return accountService.createAccount(request);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/{accountNumber}/deposit")
    public AccountResponse deposit(
            @PathVariable String accountNumber,
            @Valid @RequestBody DepositRequest request){
        return accountService.deposit(accountNumber, request);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/{accountNumber}/withdraw")
    public AccountResponse withdraw(
            @PathVariable String accountNumber,
            @Valid @RequestBody WithdrawRequest request){
        return accountService.withdraw(accountNumber, request);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/transfer")
    public AccountResponse transfer(@Valid @RequestBody TransferRequest request){
        return accountService.transfer(request);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{accountNumber}/transactions")
    public Page<TransactionResponse> getTransaction(
            @PathVariable String accountNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ){
        return accountService.getTransaction(accountNumber, PageRequest.of(page,size, Sort.by("timestamp").descending()));
    }
}
