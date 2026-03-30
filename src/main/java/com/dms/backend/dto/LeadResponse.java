package com.dms.backend.dto;

import com.dms.backend.enums.LeadStage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO for lead data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LeadResponse {
    private Long id;
    private Long dealerId;
    private String dealerName;
    private Long customerId;
    private String customerName;
    private String customerMobile;
    private Long assignedEmployeeId;
    private String assignedEmployeeCode;
    private String assignedEmployeeName;
    private String leadCode;
    private String title;
    private String source;
    private String priority;
    private LeadStage stage;
    private String interestedModel;
    private String expectedPurchaseTimeline;
    private String notes;
    private String nextFollowUpAt;
    private String lastContactAt;
    private String createdAt;
    private String updatedAt;
}
