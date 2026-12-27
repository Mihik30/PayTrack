package com.example.digital_wallet.dto;

import java.time.Instant;
import com.example.digital_wallet.entity.TransactionTypes;

public record TransactionResponse(
        Long id ,
        TransactionTypes type ,
        String direction, // IN or OUT
        String counterparty,
        String category,
        Long amount ,
        Instant createdAt
) {
}
