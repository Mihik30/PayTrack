package com.example.digital_wallet.dto;

import java.util.List;

public record ExpenseSummary(
        long totalSpent,
        long transactionCount,
        List<CategoryTotal> byCategory,
        List<MonthTotal> monthlyTrend
) {
}
