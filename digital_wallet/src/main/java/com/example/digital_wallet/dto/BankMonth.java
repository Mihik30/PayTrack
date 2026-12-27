package com.example.digital_wallet.dto;

public record BankMonth(
        String month,
        long income,
        long outgoing,
        long within
) {
}
