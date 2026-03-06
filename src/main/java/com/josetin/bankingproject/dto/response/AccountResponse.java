package com.josetin.bankingproject.dto.response;

import java.math.BigDecimal;

public record AccountResponse(
        String accountNumber,
        String accountHolderName,
        BigDecimal balance
) {
}
