package com.example.digital_wallet.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import com.example.digital_wallet.entity.Transaction;

//public interface TransactionRepository extends JpaRepository<Transaction , Long> {
//    boolean existsByCreatedByIdAndIdempotencyKey(Long id , String idempotencyKey);
//}

public interface TransactionRepository extends JpaRepository<Transaction , Long>  , JpaSpecificationExecutor<Transaction> {
    boolean existsByCreatedByIdAndIdempotencyKey(Long id , String idempotencyKey);

    Optional<Transaction> findByCreatedBy_IdAndIdempotencyKey(Long userId, String idempotencyKey);


    @EntityGraph(attributePaths = {"fromWallet.user", "toWallet.user", "category"})
    Page<Transaction> findAll(Specification<Transaction> spec, Pageable pageable);


    @EntityGraph(attributePaths = {"fromWallet.user.bank", "toWallet.user.bank", "category"})
    List<Transaction> findAll(Specification<Transaction> spec);

//    @Query("""
//       SELECT COUNT(t) > 0
//       FROM Transaction t
//       WHERE t.createdBy.id = :userId
//         AND t.idempotencyKey = :idempotencyKey
//       """)
//    boolean existsTransaction(@Param("userId") Long userId, @Param("idempotencyKey") String idempotencyKey);


}