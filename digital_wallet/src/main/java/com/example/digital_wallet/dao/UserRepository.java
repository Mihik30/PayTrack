package com.example.digital_wallet.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import com.example.digital_wallet.entity.User;

public interface UserRepository extends JpaRepository<User ,Long> {
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);
}
