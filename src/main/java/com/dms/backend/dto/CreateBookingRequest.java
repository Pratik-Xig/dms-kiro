package com.dms.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request body for creating a booking.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateBookingRequest {

    @NotNull(message = "Quotation id must not be null")
    private Long quotationId;

    @NotNull(message = "Lead id must not be null")
    private Long leadId;

    @NotNull(message = "Customer id must not be null")
    private Long customerId;

    /** Optional for non-admin actors; service resolves scope. */
    private Long dealerId;

    private Long assignedEmployeeId;

    @Size(max = 50, message = "Booking code must not exceed 50 characters")
    private String bookingCode;

    private LocalDateTime bookingDate;

    private BigDecimal advanceAmount;

    private LocalDateTime expectedDeliveryDate;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
}
