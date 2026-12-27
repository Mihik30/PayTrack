package com.example.digital_wallet.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import com.example.digital_wallet.dto.PageResponse;
import com.example.digital_wallet.dto.TransactionResponse;
import com.example.digital_wallet.entity.TransactionTypes;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }


    @GetMapping
    public PageResponse<TransactionResponse> list(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) TransactionTypes type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long minAmount,
            @RequestParam(required = false) Long maxAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return transactionService.search(user, from, to, type, categoryId, minAmount, maxAmount, page, size);
    }

    @GetMapping("/export")
    public ResponseEntity<String> export(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) TransactionTypes type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long minAmount,
            @RequestParam(required = false) Long maxAmount) {
        String csv = transactionService.exportCsv(user, from, to, type, categoryId, minAmount, maxAmount);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"transactions.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body("\uFEFF" + csv);
                // The BOM (byte order mark) helps excel read UTF-8 charactors properly
                // coz special symbols like rupee
    }
}