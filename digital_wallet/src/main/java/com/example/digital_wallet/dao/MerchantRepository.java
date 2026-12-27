package com.example.digital_wallet.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.digital_wallet.entity.Merchant;

public interface MerchantRepository extends JpaRepository<Merchant , Long> {
}
