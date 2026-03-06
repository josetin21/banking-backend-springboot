package com.josetin.bankingproject.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record WithdrawRequest(

        @NotNull(message = "Amount is required")
        @Positive(message = "Withdrawal amount must be positive")
        BigDecimal amount
) {
}
