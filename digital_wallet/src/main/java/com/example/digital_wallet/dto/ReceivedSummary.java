package com.example.digital_wallet.dto;

import java.util.List;

public record ReceivedSummary (
        long totalReceived,
        long paymentCount ,
        long averagePayment,
        int uniquePayers ,
        List<MonthTotal> monthlyTrend,
        List<CategoryTotal> byCategory,
        List<PayerTotal> topPayers
) {

}
