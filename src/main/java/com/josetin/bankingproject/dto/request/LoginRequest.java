package com.josetin.bankingproject.dto.request;

public record LoginRequest(
        String username,
        String password
) {
}
