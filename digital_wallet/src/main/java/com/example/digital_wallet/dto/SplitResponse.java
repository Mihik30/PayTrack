package com.example.digital_wallet.dto;

import java.time.Instant;
import java.util.List;

public record SplitResponse(
        Long id,
        String title,
        Long totalAmount,
        String category,
        Instant createdAt,
        Long collected,
        List<ShareResponse> shares
) {
}
