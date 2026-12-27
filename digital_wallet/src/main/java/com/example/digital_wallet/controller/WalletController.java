package com.example.digital_wallet.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.example.digital_wallet.dto.AddMoneyRequest;
import com.example.digital_wallet.dto.WalletResponse;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.service.WalletService;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public WalletResponse getWallet(@AuthenticationPrincipal User user) {
        return walletService.getWallet(user);
    }

    @PostMapping("/add")
    public WalletResponse add(@AuthenticationPrincipal User user,
                              @RequestHeader("Idempotency-Key") String key,
                              @Valid @RequestBody AddMoneyRequest req) {
        return walletService.addMoney(user, req.amount(), key);
    }

}