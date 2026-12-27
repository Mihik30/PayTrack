package com.example.digital_wallet.dao;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import com.example.digital_wallet.entity.Wallet;

public interface WalletRepository extends JpaRepository<Wallet , Long> {

    Optional<Wallet> findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w from Wallet w where w.user.id = :userId")
    Optional<Wallet> findByUserIdForUpdate(@Param("userId") Long id);

    @Query("select w.id from Wallet w where w.user.id = :userid")
    Optional<Long> findIdByUserId(@Param("userid") Long userid);

    @Query("select w.id from Wallet w where w.user.email = :email")
    Optional<Long> findIdByUserEmail(@Param("email") String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Wallet w where w.id = :id")
    Optional<Wallet> findByIdForUpdate(@Param("id") Long id);

}
