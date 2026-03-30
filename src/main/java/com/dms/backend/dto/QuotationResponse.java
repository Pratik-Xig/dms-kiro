package com.dms.backend.dto;

import com.dms.backend.enums.QuotationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Response DTO for quotation data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuotationResponse {
    private Long id;
    private Long leadId;
    private String leadCode;
    private Long customerId;
    private String customerName;
    private Long dealerId;
    private String dealerName;
    private Long assignedEmployeeId;
    private String assignedEmployeeCode;
    private String assignedEmployeeName;
    private String quotationCode;
    private QuotationStatus status;
    private Integer version;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal taxPercentage;
    private BigDecimal finalAmount;
    private String validUntil;
    private String notes;
    private String createdAt;
    private String updatedAt;
}
