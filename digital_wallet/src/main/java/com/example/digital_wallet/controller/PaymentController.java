package com.example.digital_wallet.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.example.digital_wallet.dto.PaymentRequest;
import com.example.digital_wallet.dto.WalletResponse;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.service.WalletService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final WalletService walletService;

    public PaymentController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public WalletResponse pay(@AuthenticationPrincipal User user,
                              @RequestHeader("Idempotency-Key") String key,
                              @Valid @RequestBody PaymentRequest req) {
        return walletService.pay(user, req, key);
    }
}