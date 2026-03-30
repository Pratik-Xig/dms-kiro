package com.dms.backend.dto;

import com.dms.backend.enums.QuotationStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Filter request for quotation search endpoints.
 */
@Getter
@Setter
@NoArgsConstructor
public class QuotationFilterRequest extends BaseFilterRequest {

    private Long dealerId;

    private Long leadId;

    private Long customerId;

    private Long assignedEmployeeId;

    private QuotationStatus status;

    private String validUntilBefore;

    private String validUntilAfter;

    private String keyword;
}
