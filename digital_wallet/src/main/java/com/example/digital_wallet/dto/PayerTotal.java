package com.example.digital_wallet.dto;

public record PayerTotal(
        String name,
        long total,
        long count
) {
}
