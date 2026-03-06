package com.josetin.bankingproject.mapper;

import com.josetin.bankingproject.dto.response.AccountResponse;
import com.josetin.bankingproject.entity.Account;

public class AccountMapper {

    public static AccountResponse toResponse(Account account){
        return new AccountResponse(
                account.getAccountNumber(),
                account.getAccountHolderName(),
                account.getBalance()
        );
    }
}
