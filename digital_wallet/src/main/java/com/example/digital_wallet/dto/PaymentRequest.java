package com.example.digital_wallet.dto;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(
        @NotNull Long merchantId,
        @NotNull @Positive @Max(1_000_000) Long amount,
        @NotNull Long categoryId
) {
}
