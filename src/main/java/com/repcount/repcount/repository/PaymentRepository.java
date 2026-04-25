package com.repcount.repcount.repository;

import com.repcount.repcount.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // All payments in a branch between two timestamps (for revenue calculations)
    List<Payment> findByBranchIdAndPaidAtBetween(Long branchId, LocalDateTime start, LocalDateTime end);

    // Sum of revenue in a branch between two timestamps (for "Today's Revenue" KPI)
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
            "WHERE p.branch.id = :branchId AND p.paidAt BETWEEN :start AND :end")
    BigDecimal sumRevenueByBranchBetween(
            @Param("branchId") Long branchId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // All payments for a specific member (for member profile view)
    List<Payment> findByMemberIdOrderByPaidAtDesc(Long memberId);
}