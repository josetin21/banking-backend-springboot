package com.josetin.bankingproject.service;

import com.josetin.bankingproject.dto.request.CreateAccountRequest;
import com.josetin.bankingproject.dto.request.DepositRequest;
import com.josetin.bankingproject.dto.request.TransferRequest;
import com.josetin.bankingproject.dto.request.WithdrawRequest;
import com.josetin.bankingproject.dto.response.AccountResponse;
import com.josetin.bankingproject.dto.response.TransactionResponse;
import com.josetin.bankingproject.entity.Account;
import com.josetin.bankingproject.entity.Transaction;
import com.josetin.bankingproject.entity.TransactionType;
import com.josetin.bankingproject.entity.User;
import com.josetin.bankingproject.exception.AccountNotFoundException;
import com.josetin.bankingproject.exception.DuplicateAccountException;
import com.josetin.bankingproject.exception.InsufficientBalanceException;
import com.josetin.bankingproject.exception.InvalidTransferException;
import com.josetin.bankingproject.mapper.AccountMapper;
import com.josetin.bankingproject.mapper.TransactionMapper;
import com.josetin.bankingproject.repo.AccountRepository;
import com.josetin.bankingproject.repo.TransactionRepository;
import com.josetin.bankingproject.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public AccountResponse createAccount(CreateAccountRequest request){
        String generatedAccountNumber = generateAccountNumber();

        accountRepository.findByAccountNumber(generatedAccountNumber)
                .ifPresent(acc->{
                    throw new DuplicateAccountException("Account number already exists");
                });

        Account account = Account.builder()
                .accountNumber(generatedAccountNumber)
                .accountHolderName(request.accountHolderName())
                .balance(request.initialBalance())
                .ownerUserName(request.ownerUsername())
                .build();

        Account saved = accountRepository.save(account); 

        return  AccountMapper.toResponse(account);
    }

    private void validateOwnerShip(Account account){
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();
        if(!account.getOwnerUserName().equals(username)){
            throw new AccessDeniedException("You cannot access this account");
        }
    }

    private String generateAccountNumber(){
        return "ACC-" + UUID.randomUUID().toString().substring(0,8);
    }

    @Override
    @Transactional
    public AccountResponse deposit(String accountNumber, DepositRequest request){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->
                        new AccountNotFoundException("Account not found"));

        validateOwnerShip(account);

        BigDecimal newBalance = account.getBalance().add(request.amount());

        account.setBalance(newBalance);

        transactionRepository.save(
                Transaction.builder()
                        .accountNumber(account.getAccountNumber())
                        .type(TransactionType.DEPOSIT)
                        .amount(request.amount())
                        .timestamp(LocalDateTime.now())
                        .build()
        );

        return AccountMapper.toResponse(account);
    }

    @Override
    @Transactional
    public AccountResponse withdraw(String accountNumber, WithdrawRequest request){

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->
                        new AccountNotFoundException("Account not found"));

        validateOwnerShip(account);

        if(account.getBalance().compareTo(request.amount()) < 0){
            throw new InsufficientBalanceException("Insufficient Balance");
        }

        account.setBalance(account.getBalance().subtract(request.amount()));

        transactionRepository.save(
                Transaction.builder()
                        .accountNumber(account.getAccountNumber())
                        .type(TransactionType.WITHDRAW)
                        .amount(request.amount())
                        .timestamp(LocalDateTime.now())
                        .build()
        );

        return AccountMapper.toResponse(account);
    }

    @Override
    @Transactional
    public AccountResponse transfer(TransferRequest request){
        if(request.fromAccountNumber().equals(request.toAccountNumber())){
            throw new InvalidTransferException("Cannot Transfer to same Account");
        }

        Account fromAccount = accountRepository
                .findByAccountNumber(request.fromAccountNumber())
                .orElseThrow(()->
                        new AccountNotFoundException("From account not Found"));

        validateOwnerShip(fromAccount);


        Account toAccount = accountRepository
                .findByAccountNumber(request.toAccountNumber())
                .orElseThrow(()->
                        new AccountNotFoundException("To account not Found"));

        if (fromAccount.getBalance().compareTo(request.amount()) < 0){
            throw new InsufficientBalanceException("Insufficient balance");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.amount()));

        toAccount.setBalance(toAccount.getBalance().add(request.amount()));

        transactionRepository.save(
                Transaction.builder()
                        .accountNumber(fromAccount.getAccountNumber())
                        .type(TransactionType.TRANSFER_OUT)
                        .amount(request.amount())
                        .timestamp(LocalDateTime.now())
                        .build()
        );

        transactionRepository.save(
                Transaction.builder()
                        .accountNumber(toAccount.getAccountNumber())
                        .type(TransactionType.TRANSFER_IN)
                        .amount(request.amount())
                        .timestamp(LocalDateTime.now())
                        .build()
        );

        return AccountMapper.toResponse(fromAccount);
    }

    public Page<TransactionResponse> getTransaction(
            String accountNumber,
            Pageable pageable
    ){
        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(()->
                        new AccountNotFoundException("Account not Found"));

        validateOwnerShip(account);

        return transactionRepository
                .findByAccountNumber(accountNumber,pageable)
                .map(TransactionMapper::toResponse);
    }
}
