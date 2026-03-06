package com.josetin.bankingproject.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(

        @NotBlank(message = "From account is Required")
        String fromAccountNumber,

        @NotBlank(message = "To account is Required")
        String toAccountNumber,

        @NotNull(message = "Amount is Required")
        @Positive(message = "Transfer amount must be positive")
        BigDecimal amount
) {
}
