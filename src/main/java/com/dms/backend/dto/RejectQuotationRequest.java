package com.dms.backend.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for rejecting a quotation.
 */
@Getter
@Setter
@NoArgsConstructor
public class RejectQuotationRequest {
    // Empty payload; action is implicit in endpoint
}
