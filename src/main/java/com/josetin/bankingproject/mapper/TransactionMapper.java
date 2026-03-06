package com.josetin.bankingproject.mapper;

import com.josetin.bankingproject.dto.response.TransactionResponse;
import com.josetin.bankingproject.entity.Transaction;

public class TransactionMapper {

    public static TransactionResponse toResponse(Transaction tx){
        return new TransactionResponse(
                tx.getAccountNumber(),
                tx.getType().name(),
                tx.getAmount(),
                tx.getTimestamp()
        );
    }
}
