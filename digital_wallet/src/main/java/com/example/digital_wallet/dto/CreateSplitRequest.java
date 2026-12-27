package com.example.digital_wallet.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public record CreateSplitRequest(
        @NotBlank @Size(max = 100) String title,
        @NotNull @Positive @Max(1_000_000) Long totalAmount,
        @NotNull Long categoryId,
        @NotEmpty @Size(max = 10) List<@NotBlank @Email String> emails
        ) {
}
