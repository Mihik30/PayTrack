package com.example.digital_wallet.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.example.digital_wallet.dto.TransferRequest;
import com.example.digital_wallet.dto.WalletResponse;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.service.WalletService;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final WalletService walletService;


    public TransferController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public WalletResponse transfer(
            @AuthenticationPrincipal User user, // this tells spring to grab the current logged in user
            @RequestHeader("Idempotency-key") String key,
            @Valid @RequestBody TransferRequest req
            ) {
        return walletService.transfer(user , req , key);
    }

}
