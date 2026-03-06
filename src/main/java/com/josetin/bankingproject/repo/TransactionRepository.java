package com.josetin.bankingproject.repo;

import com.josetin.bankingproject.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByAccountNumber (String accountNumber, Pageable pageable);
}
