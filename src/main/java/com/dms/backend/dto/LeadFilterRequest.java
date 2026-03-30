package com.dms.backend.dto;

import com.dms.backend.enums.LeadStage;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Filter request for lead search endpoints.
 */
@Getter
@Setter
@NoArgsConstructor
public class LeadFilterRequest extends BaseFilterRequest {

    private Long dealerId;

    private Long customerId;

    private Long assignedEmployeeId;

    private LeadStage stage;

    private String source;

    private String priority;

    private String keyword;
}
