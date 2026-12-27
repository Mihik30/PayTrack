package com.example.digital_wallet.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import com.example.digital_wallet.entity.BillSplit;

public interface BillSplitRepository extends JpaRepository<BillSplit , Long> {

    @EntityGraph(attributePaths = "category")
    @Query("""
           SELECT b 
           FROM BillSplit b 
           WHERE b.createdBy.id = :userId 
           ORDER BY b.id DESC
           """)
    List<BillSplit> findByUserIdOrdered(@Param("userId") Long userId);

}
