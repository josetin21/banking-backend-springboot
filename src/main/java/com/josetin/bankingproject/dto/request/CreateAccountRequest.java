package com.josetin.bankingproject.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank(message = "Account holder name is required")
        String accountHolderName,

        @NotNull(message = "Initial balance is required")
        @Positive(message = "Initial balance must be positive")
        BigDecimal initialBalance,

        String ownerUsername
) {
}
