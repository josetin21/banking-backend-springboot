package com.josetin.bankingproject.intergration;


import com.josetin.bankingproject.dto.request.CreateAccountRequest;
import com.josetin.bankingproject.dto.request.DepositRequest;
import com.josetin.bankingproject.dto.request.TransferRequest;
import com.josetin.bankingproject.dto.request.WithdrawRequest;
import com.josetin.bankingproject.exception.InsufficientBalanceException;
import com.josetin.bankingproject.repo.AccountRepository;
import com.josetin.bankingproject.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Transactional
@Rollback
public class AccountServiceIntergrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void deposit_shouldPersistsBalanceChange(){

        var createRequest = new CreateAccountRequest("Josetin", BigDecimal.valueOf(1000));

        var accountResponse = accountService.createAccount(createRequest);

        var depositRequest = new DepositRequest(BigDecimal.valueOf(500));

        var updated = accountService.deposit(
                accountResponse.accountNumber(),
                depositRequest
        );

        assertEquals(
                BigDecimal.valueOf(1500),
                updated.balance()
        );

        var savedAccount = accountRepository
                .findByAccountNumber(accountResponse.accountNumber())
                .orElseThrow();

        assertEquals(
                BigDecimal.valueOf(1500),
                savedAccount.getBalance()
        );

    }

    @Test
    void transfer_shouldRollBack_whenExceptionOccurs(){

        var acc1 = accountService.createAccount(
                new CreateAccountRequest("A", BigDecimal.valueOf(1000))
        );

        var acc2 = accountService.createAccount(
                new CreateAccountRequest("B", BigDecimal.valueOf(500))
        );

        var transferRequest = new TransferRequest(
                acc1.accountNumber(),
                acc2.accountNumber(),
                BigDecimal.valueOf(2000) //more than balance
        );

        assertThrows(
                InsufficientBalanceException.class,
                ()-> accountService.transfer(transferRequest)
        );

        var refreshedAcc1 = accountRepository.findByAccountNumber(acc1.accountNumber())
                .orElseThrow();

        var refreshedAcc2 = accountRepository.findByAccountNumber(acc2.accountNumber())
                .orElseThrow();

        assertEquals(BigDecimal.valueOf(1000), refreshedAcc1.getBalance());
        assertEquals(BigDecimal.valueOf(500), refreshedAcc2.getBalance());
    }

    @Test
    void concurerntWithdraw_shouldFailOneTransaction() throws Exception{

        var account = accountService.createAccount(
                new CreateAccountRequest("Josetin", BigDecimal.valueOf(1000))
        );

        Runnable task = () ->{
            try{
                accountService.withdraw(
                        account.accountNumber(),
                        new WithdrawRequest(BigDecimal.valueOf(800))
                );
            }catch (Exception ignored){}
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        var updated = accountRepository.findByAccountNumber(account.accountNumber())
                .orElseThrow();

        // Balance should never be negative
        assertTrue(updated.getBalance().compareTo(BigDecimal.ZERO) >= 0);
    }

}
