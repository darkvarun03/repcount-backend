package com.repcount.repcount.service;

import com.repcount.repcount.dto.DashboardResponse;
import com.repcount.repcount.model.Branch;
import com.repcount.repcount.model.Member;
import com.repcount.repcount.repository.BranchRepository;
import com.repcount.repcount.repository.CheckinRepository;
import com.repcount.repcount.repository.MemberRepository;
import com.repcount.repcount.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final BranchRepository branchRepository;
    private final MemberRepository memberRepository;
    private final PaymentRepository paymentRepository;
    private final CheckinRepository checkinRepository;

    public DashboardResponse getDashboard(Long ownerId, Long branchId) {
        // 1. Get the branch
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new RuntimeException("Branch not found: " + branchId));

        // 2. Verify the branch belongs to this owner (security check)
        if (!branch.getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("You don't own this branch");
        }

        // 3. How many branches does this owner have total?
        int totalBranches = branchRepository.findByOwnerId(ownerId).size();

        // 4. Set up time ranges we'll reuse
        LocalDate today = LocalDate.now();
        LocalDateTime startOfToday = today.atStartOfDay();
        LocalDateTime endOfToday = today.atTime(LocalTime.MAX);
        LocalDateTime startOfYesterday = today.minusDays(1).atStartOfDay();
        LocalDateTime endOfYesterday = today.minusDays(1).atTime(LocalTime.MAX);
        LocalDateTime oneWeekAgo = today.minusDays(7).atStartOfDay();

        // 5. REVENUE — today vs yesterday
        BigDecimal todayRevenue = paymentRepository
                .sumRevenueByBranchBetween(branchId, startOfToday, endOfToday);
        BigDecimal yesterdayRevenue = paymentRepository
                .sumRevenueByBranchBetween(branchId, startOfYesterday, endOfYesterday);

        double changePercent = calculateChangePercent(todayRevenue, yesterdayRevenue);

        // 6. MEMBERS — active count + new this week
        long activeMembers = memberRepository
                .countByBranchIdAndStatus(branchId, Member.MemberStatus.ACTIVE);
        long newThisWeek = memberRepository
                .countByBranchIdAndJoinedAtAfter(branchId, oneWeekAgo);

        // 7. CHECK-INS — today's count + peak hour
        long todayCheckins = checkinRepository
                .countByBranchIdAndCheckinAtBetween(branchId, startOfToday, endOfToday);

        String peakHour = calculatePeakHour(branchId, startOfToday, endOfToday);

        // 8. OVERDUE + EXPIRING
        long overdueCount = memberRepository
                .countByBranchIdAndStatus(branchId, Member.MemberStatus.OVERDUE);

        List<Member> expiringMembers = memberRepository
                .findByBranchIdAndPlanEndDateBetween(branchId, today, today.plusDays(7));
        long expiringCount = expiringMembers.size();

        // 9. Build the response
        return DashboardResponse.builder()
                .branchId(branch.getId())
                .branchName(branch.getName())
                .totalBranches(totalBranches)
                .ownerName(branch.getOwner().getName())
                .todayDate(formatDate(today))
                .todayRevenue(todayRevenue)
                .yesterdayRevenue(yesterdayRevenue)
                .revenueChangePercent(changePercent)
                .activeMembers(activeMembers)
                .newMembersThisWeek(newThisWeek)
                .todayCheckins(todayCheckins)
                .peakHour(peakHour)
                .overdueCount(overdueCount)
                .expiringCount(expiringCount)
                .build();
    }

    private double calculateChangePercent(BigDecimal today, BigDecimal yesterday) {
        if (yesterday == null || yesterday.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        BigDecimal diff = today.subtract(yesterday);
        BigDecimal percent = diff.multiply(BigDecimal.valueOf(100))
                .divide(yesterday, 2, RoundingMode.HALF_UP);
        return percent.doubleValue();
    }

    private String calculatePeakHour(Long branchId, LocalDateTime start, LocalDateTime end) {
        List<Object[]> result = checkinRepository.findPeakHourByBranch(branchId, start, end);
        if (result.isEmpty()) {
            return "No check-ins yet";
        }
        Object[] topRow = result.get(0);
        int hour = ((Number) topRow[0]).intValue();
        int nextHour = (hour + 1) % 24;
        return String.format("%02d:00 - %02d:00", hour, nextHour);
    }

    private String formatDate(LocalDate date) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE · MMMM d");
        return date.format(fmt);
    }
}
