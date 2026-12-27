package com.example.digital_wallet.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.digital_wallet.dto.LoginResponse;
import com.example.digital_wallet.entity.User;

@RestController("/api/me")
public class MeController {

    @GetMapping("/api/me")
    public LoginResponse me(@AuthenticationPrincipal User user){
        return new LoginResponse(null , user.getName() , user.getRole());
    }

}
