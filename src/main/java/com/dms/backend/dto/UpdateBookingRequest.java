package com.dms.backend.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request body for updating mutable booking fields.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateBookingRequest {

    private Long assignedEmployeeId;

    private LocalDateTime bookingDate;

    private BigDecimal advanceAmount;

    private LocalDateTime expectedDeliveryDate;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
}
