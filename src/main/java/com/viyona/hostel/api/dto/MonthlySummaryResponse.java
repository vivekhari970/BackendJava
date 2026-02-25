package com.viyona.hostel.api.dto;

import java.math.BigDecimal;

public class MonthlySummaryResponse {
    private long totalMembers;
    private long activeCount;
    private long partialCount;
    private long pendingCount;

    private BigDecimal expectedAmount;
    private BigDecimal collectedAmount;
    private BigDecimal pendingAmount;

    public MonthlySummaryResponse() {
    }

    public MonthlySummaryResponse(long totalMembers, long activeCount, long partialCount, long pendingCount,
            BigDecimal expectedAmount, BigDecimal collectedAmount, BigDecimal pendingAmount) {
        this.totalMembers = totalMembers;
        this.activeCount = activeCount;
        this.partialCount = partialCount;
        this.pendingCount = pendingCount;
        this.expectedAmount = expectedAmount;
        this.collectedAmount = collectedAmount;
        this.pendingAmount = pendingAmount;
    }

    public long getTotalMembers() {
        return totalMembers;
    }

    public void setTotalMembers(long totalMembers) {
        this.totalMembers = totalMembers;
    }

    public long getActiveCount() {
        return activeCount;
    }

    public void setActiveCount(long activeCount) {
        this.activeCount = activeCount;
    }

    public long getPartialCount() {
        return partialCount;
    }

    public void setPartialCount(long partialCount) {
        this.partialCount = partialCount;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(long pendingCount) {
        this.pendingCount = pendingCount;
    }

    public BigDecimal getExpectedAmount() {
        return expectedAmount;
    }

    public void setExpectedAmount(BigDecimal expectedAmount) {
        this.expectedAmount = expectedAmount;
    }

    public BigDecimal getCollectedAmount() {
        return collectedAmount;
    }

    public void setCollectedAmount(BigDecimal collectedAmount) {
        this.collectedAmount = collectedAmount;
    }

    public BigDecimal getPendingAmount() {
        return pendingAmount;
    }

    public void setPendingAmount(BigDecimal pendingAmount) {
        this.pendingAmount = pendingAmount;
    }
}
