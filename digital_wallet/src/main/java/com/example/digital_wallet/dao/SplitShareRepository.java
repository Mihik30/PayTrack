package com.example.digital_wallet.dao;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.example.digital_wallet.entity.SplitShare;

public interface SplitShareRepository extends JpaRepository<SplitShare , Long> {

    @EntityGraph(attributePaths = "user")
    List<SplitShare> findBySplitIdIn(Collection<Long> splitIds);

    @EntityGraph(attributePaths = {"split.createdBy", "split.category"})
    List<SplitShare> findByUserIdOrderByIdDesc(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SplitShare s where s.id = :id")
    Optional<SplitShare> findByIdForUpdate(@Param("id") Long id);

}
