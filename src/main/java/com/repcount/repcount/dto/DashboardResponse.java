package com.repcount.repcount.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DashboardResponse {

    // Branch info
    private Long branchId;
    private String branchName;
    private int totalBranches;

    // Owner greeting
    private String ownerName;
    private String todayDate;

    // Revenue
    private BigDecimal todayRevenue;
    private BigDecimal yesterdayRevenue;
    private double revenueChangePercent;

    // Members
    private long activeMembers;
    private long newMembersThisWeek;

    // Check-ins
    private long todayCheckins;
    private String peakHour;

    // Alerts
    private long overdueCount;
    private long expiringCount;
}
