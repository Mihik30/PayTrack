package com.example.digital_wallet.dto;

import java.time.Instant;

public record OwedShareResponse(
        Long shareId,
        String title,
        String creatorName,
        String category,
        Long amount,
        String status,
        Instant createdAt
) {
}
