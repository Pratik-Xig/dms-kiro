package com.dms.backend.dto;

import com.dms.backend.enums.BookingStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Filter request for booking search endpoints.
 */
@Getter
@Setter
@NoArgsConstructor
public class BookingFilterRequest extends BaseFilterRequest {

    private Long dealerId;

    private Long quotationId;

    private Long leadId;

    private Long customerId;

    private Long assignedEmployeeId;

    private BookingStatus status;

    private String bookingDateFrom;

    private String bookingDateTo;

    private String expectedDeliveryDateFrom;

    private String expectedDeliveryDateTo;

    private String keyword;
}
