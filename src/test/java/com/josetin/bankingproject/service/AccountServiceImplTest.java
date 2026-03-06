package com.josetin.bankingproject.service;

import com.josetin.bankingproject.dto.request.DepositRequest;
import com.josetin.bankingproject.dto.request.TransferRequest;
import com.josetin.bankingproject.dto.request.WithdrawRequest;
import com.josetin.bankingproject.entity.Account;
import com.josetin.bankingproject.exception.InsufficientBalanceException;
import com.josetin.bankingproject.repo.AccountRepository;
import com.josetin.bankingproject.repo.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;


import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    @BeforeEach
    void setup(){
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void deposit_shouldIncreaseBalance(){

        Account account = Account.builder()
                .accountNumber("ACC-e322fa70")
                .accountHolderName("Josetin")
                .balance(BigDecimal.valueOf(1000))
                .build();

        when(accountRepository.findByAccountNumber("ACC-e322fa70"))
                .thenReturn(Optional.of(account));

        DepositRequest request = new DepositRequest(BigDecimal.valueOf(500));

        var response = accountService.deposit("ACC-e322fa70", request);

        assertEquals(
                BigDecimal.valueOf(1500),
                response.balance()
        );

    }

    @Test
    void deposit_shouldThrowException_whenAccountNotFound(){

        when(accountRepository.findByAccountNumber("ACC-999"))
                .thenReturn(Optional.empty());

        DepositRequest request = new DepositRequest(BigDecimal.valueOf(500));

        assertThrows(
                RuntimeException.class,
                ()->accountService.deposit("ACC-999",request)
        );
    }

    @Test
    void withdraw_shouldThrowException_whenInsufficientBalance(){

        Account account = Account.builder()
                .accountNumber("ACC-123")
                .accountHolderName("Josetin")
                .balance(BigDecimal.valueOf(1000))
                .build();

        when(accountRepository.findByAccountNumber("ACC-123"))
                .thenReturn(Optional.of(account));

        var request = new WithdrawRequest(BigDecimal.valueOf(2000));

        assertThrows(
                InsufficientBalanceException.class,
                ()-> accountService.withdraw("ACC-123",request)
        );
    }

    @Test
    void transfer_shouldMoveMoneyBetweenAccounts(){
        Account fromAccount = Account.builder()
                .accountNumber("ACC-1")
                .accountHolderName("Josetin")
                .balance(BigDecimal.valueOf(5000))
                .build();

        Account toAccount = Account.builder()
                .accountNumber("ACC-2")
                .accountHolderName("Karvin")
                .balance(BigDecimal.valueOf(1000))
                .build();

        when(accountRepository.findByAccountNumber("ACC-1"))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findByAccountNumber("ACC-2"))
                .thenReturn(Optional.of(toAccount));

        var request = new TransferRequest(
                "ACC-1",
                "ACC-2",
                BigDecimal.valueOf(2000)
        );

        accountService.transfer(request);

        assertEquals(BigDecimal.valueOf(3000), fromAccount.getBalance());
        assertEquals(BigDecimal.valueOf(3000), toAccount.getBalance());

    }

    @Test
    void transfer_shouldThrowException_whenInsufficientBalance(){
        Account fromAccount = Account.builder()
                .accountNumber("ACC-1")
                .balance(BigDecimal.valueOf(500))
                .build();

        Account toAccount = Account.builder()
                .accountNumber("ACC-2")
                .balance(BigDecimal.valueOf(1000))
                .build();

        when(accountRepository.findByAccountNumber("ACC-1"))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findByAccountNumber("ACC-2"))
                .thenReturn(Optional.of(toAccount));

        var request = new TransferRequest(
                "ACC-1",
                "ACC-2",
                BigDecimal.valueOf(2000)
        );

       assertThrows(
               InsufficientBalanceException.class,
               ()-> accountService.transfer(request)
       );

    }

}
