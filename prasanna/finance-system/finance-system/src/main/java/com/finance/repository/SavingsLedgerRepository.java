package com.finance.repository;

import com.finance.model.SavingsLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SavingsLedgerRepository extends JpaRepository<SavingsLedger, Long> {

    @Query("SELECT s FROM SavingsLedger s WHERE s.user.id = :userId")
    Optional<SavingsLedger> findByUserId(@Param("userId") Long userId);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN TRUE ELSE FALSE END FROM SavingsLedger s WHERE s.user.id = :userId")
    boolean existsByUserId(@Param("userId") Long userId);
}