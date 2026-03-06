package com.josetin.bankingproject.service;

import com.josetin.bankingproject.dto.request.CreateAccountRequest;
import com.josetin.bankingproject.dto.request.DepositRequest;
import com.josetin.bankingproject.dto.request.TransferRequest;
import com.josetin.bankingproject.dto.request.WithdrawRequest;
import com.josetin.bankingproject.dto.response.AccountResponse;
import com.josetin.bankingproject.dto.response.TransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface AccountService {

    AccountResponse createAccount(CreateAccountRequest request);
    AccountResponse deposit(String accountNumber, DepositRequest request);
    AccountResponse withdraw(String accountNumber, WithdrawRequest request);
    AccountResponse transfer(TransferRequest request);

    Page<TransactionResponse> getTransaction(
            String accountNumber,
            Pageable pageable
    );

}
