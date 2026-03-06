package com.josetin.bankingproject.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DepositRequest(

        @NotNull(message = "Amount is required")
        @Positive(message = "Deposit amount must be positive")
        BigDecimal amount
) {
}
