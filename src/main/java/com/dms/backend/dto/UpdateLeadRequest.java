package com.dms.backend.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Request body for updating mutable lead fields.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateLeadRequest {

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
