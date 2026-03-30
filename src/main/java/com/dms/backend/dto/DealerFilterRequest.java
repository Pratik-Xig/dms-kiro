package com.dms.backend.dto;

import com.dms.backend.enums.DealerStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Filter request for dealer list endpoint.
 */
@Getter
@Setter
@NoArgsConstructor
public class DealerFilterRequest extends BaseFilterRequest {

    /** Optional dealer status filter. */
    private DealerStatus status;
}
