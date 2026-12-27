package com.example.digital_wallet.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.example.digital_wallet.dto.CreateSplitRequest;
import com.example.digital_wallet.dto.SplitOverview;
import com.example.digital_wallet.dto.SplitResponse;
import com.example.digital_wallet.dto.WalletResponse;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.service.SplitService;

@RestController
@RequestMapping("/api/splits")
public class SplitController {

    private final SplitService splitService;

    public SplitController(SplitService splitService) {
        this.splitService = splitService;
    }

    @GetMapping
    public SplitOverview overview(@AuthenticationPrincipal User user) {
        return splitService.overview(user);
    }

    @PostMapping
    public SplitResponse create(@AuthenticationPrincipal User user,
                                @Valid @RequestBody CreateSplitRequest req) {
        return splitService.create(user, req);
    }

    @PostMapping("/shares/{id}/pay")
    public WalletResponse pay(@AuthenticationPrincipal User user, @PathVariable Long id,
                              @RequestHeader("Idempotency-Key") String key) {
        return splitService.pay(user, id, key);
    }
}