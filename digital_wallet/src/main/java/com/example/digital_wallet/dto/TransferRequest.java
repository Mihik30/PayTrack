package com.example.digital_wallet.dto;

import jakarta.validation.constraints.*;

public record TransferRequest(
        @NotBlank @Email String receiverEmail,
        @NotNull @Positive @Max(1_000_000) Long amount,
        @NotNull Long categoryId
) {

}
