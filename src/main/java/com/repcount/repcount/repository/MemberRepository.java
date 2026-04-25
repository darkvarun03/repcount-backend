package com.repcount.repcount.repository;

import com.repcount.repcount.model.Member;
import com.repcount.repcount.model.Member.MemberStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Count members in a branch by status (for "Active Members" KPI)
    long countByBranchIdAndStatus(Long branchId, MemberStatus status);

    // All members in a branch (for member list view)
    List<Member> findByBranchId(Long branchId);

    // Members whose plan is expiring between two dates (for "Expiring in 7 days" KPI)
    List<Member> findByBranchIdAndPlanEndDateBetween(Long branchId, LocalDate start, LocalDate end);

    // Members who joined after a given date (for "New this week" KPI)
    long countByBranchIdAndJoinedAtAfter(Long branchId, LocalDateTime after);

    // Overdue members in a branch (plan expired, not renewed)
    List<Member> findByBranchIdAndStatus(Long branchId, MemberStatus status);
}