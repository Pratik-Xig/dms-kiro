package com.dms.backend.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for accepting a quotation.
 */
@Getter
@Setter
@NoArgsConstructor
public class AcceptQuotationRequest {
    // Empty payload; action is implicit in endpoint
}
