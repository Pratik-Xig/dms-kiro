package com.dms.backend.dto;

import com.dms.backend.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Response DTO for booking data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private Long id;
    private Long quotationId;
    private String quotationCode;
    private Long leadId;
    private String leadCode;
    private Long customerId;
    private String customerName;
    private Long dealerId;
    private String dealerName;
    private Long assignedEmployeeId;
    private String assignedEmployeeCode;
    private String assignedEmployeeName;
    private String bookingCode;
    private String bookingDate;
    private BookingStatus status;
    private BigDecimal bookingAmount;
    private BigDecimal advanceAmount;
    private BigDecimal balanceAmount;
    private String expectedDeliveryDate;
    private String notes;
    private String createdAt;
    private String updatedAt;
}
