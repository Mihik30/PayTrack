package com.example.digital_wallet.controller;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.example.digital_wallet.dao.MerchantRepository;
import com.example.digital_wallet.dto.MerchantResponse;

@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    private final MerchantRepository merchantRepository;

    public MerchantController(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    @GetMapping
    public List<MerchantResponse> all() {
        return merchantRepository.findAll().stream()
                .map(m -> new MerchantResponse(m.getId(), m.getBusinessName()))
                .toList();
    }
}