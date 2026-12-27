package com.example.digital_wallet.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import com.example.digital_wallet.dto.BankSummary;
import com.example.digital_wallet.dto.ExpenseSummary;
import com.example.digital_wallet.dto.ReceivedSummary;
import com.example.digital_wallet.entity.TransactionTypes;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.service.AnalyticsService;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/expenses")
    public ExpenseSummary expenses(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) TransactionTypes type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long minAmount,
            @RequestParam(required = false) Long maxAmount) {
        return analyticsService.expense(user, from, to, type, categoryId, minAmount, maxAmount);
    }

    @GetMapping("/bank")
    public BankSummary bank(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) TransactionTypes type) {
        return analyticsService.bank(user, from, to, type);
    }

    @GetMapping("/received")
    public ReceivedSummary received(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return analyticsService.received(user, from, to);
    }
}