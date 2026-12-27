package com.example.digital_wallet.dto;

public record ShareResponse(
        Long id,
        String userName ,
        String userEmail ,
        Long amount,
        String status
) {
}
