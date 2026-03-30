package com.dms.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Request body for creating a lead.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateLeadRequest {

    /** Optional for non-admin actors; service resolves scope. */
    private Long dealerId;

    @NotNull(message = "Customer id must not be null")
    private Long customerId;

    private Long assignedEmployeeId;

    @Size(max = 50, message = "Lead code must not exceed 50 characters")
    private String leadCode;

    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Size(max = 100, message = "Source must not exceed 100 characters")
    private String source;

    @Size(max = 20, message = "Priority must not exceed 20 characters")
    private String priority;

    @Size(max = 120, message = "Interested model must not exceed 120 characters")
    private String interestedModel;

    @Size(max = 80, message = "Expected purchase timeline must not exceed 80 characters")
    private String expectedPurchaseTimeline;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;

    private LocalDateTime nextFollowUpAt;

    private LocalDateTime lastContactAt;
}
