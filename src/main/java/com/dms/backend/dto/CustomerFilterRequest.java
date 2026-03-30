package com.dms.backend.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Filter request for customer search endpoints.
 */
@Getter
@Setter
@NoArgsConstructor
public class CustomerFilterRequest extends BaseFilterRequest {

    private Long dealerId;

    private Long assignedEmployeeId;

    private String source;

    private String keyword;
}
