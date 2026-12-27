package com.example.digital_wallet.dto;

import java.util.List;

public record BankSummary(
        String bankName,
        BankTotals incoming,
        BankTotals outgoing,
        BankTotals within,
        long totalMoved,
        long transactionCount,
        List<BankMonth> monthlyTrend
) {
}
