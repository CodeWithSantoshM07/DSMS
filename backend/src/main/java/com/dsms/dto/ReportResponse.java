package com.dsms.dto;

import lombok.*;

import java.math.BigDecimal;

/**
 * Aggregated statistics for the admin Reports page.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {

    private long totalApplications;
    private long approvedCount;
    private long rejectedCount;
    private long pendingCount;
    private long underVerificationCount;
    private BigDecimal totalAmountAllocated;
}
