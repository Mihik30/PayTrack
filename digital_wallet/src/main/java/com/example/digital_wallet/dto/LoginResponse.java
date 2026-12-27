package com.example.digital_wallet.dto;
import com.example.digital_wallet.entity.Role;


public record LoginResponse(
        String token ,
        String name ,
        Role role
) {
}
