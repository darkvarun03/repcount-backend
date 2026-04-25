package com.repcount.repcount.repository;

import com.repcount.repcount.model.Checkin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CheckinRepository extends JpaRepository<Checkin, Long> {

    // Count check-ins in a branch between two timestamps (for "Today's Check-ins" KPI)
    long countByBranchIdAndCheckinAtBetween(Long branchId, LocalDateTime start, LocalDateTime end);

    // All check-ins in a branch between two timestamps (to calculate peak hour)
    List<Checkin> findByBranchIdAndCheckinAtBetween(Long branchId, LocalDateTime start, LocalDateTime end);

    // Peak hour query — groups check-ins by hour and finds the busiest one
    @Query("SELECT HOUR(c.checkinAt) as hr, COUNT(c) as cnt FROM Checkin c " +
            "WHERE c.branch.id = :branchId AND c.checkinAt BETWEEN :start AND :end " +
            "GROUP BY HOUR(c.checkinAt) " +
            "ORDER BY cnt DESC")
    List<Object[]> findPeakHourByBranch(
            @Param("branchId") Long branchId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // All check-ins for a specific member (for member profile - attendance history)
    List<Checkin> findByMemberIdOrderByCheckinAtDesc(Long memberId);
}