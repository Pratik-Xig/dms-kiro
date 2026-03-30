package com.dms.backend.service;

import com.dms.backend.dto.AcceptQuotationRequest;
import com.dms.backend.dto.CreateQuotationRequest;
import com.dms.backend.dto.QuotationFilterRequest;
import com.dms.backend.dto.QuotationResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.RejectQuotationRequest;
import com.dms.backend.dto.UpdateQuotationRequest;

/**
 * Contract for quotation-domain operations.
 */
public interface QuotationService {

    QuotationResponse createQuotation(CreateQuotationRequest request);

    QuotationResponse updateQuotation(Long quotationId, UpdateQuotationRequest request);

    QuotationResponse acceptQuotation(Long quotationId, AcceptQuotationRequest request);

    QuotationResponse rejectQuotation(Long quotationId, RejectQuotationRequest request);

    QuotationResponse findQuotationById(Long quotationId);

    PagedResponse<QuotationResponse> searchQuotations(QuotationFilterRequest request);

    void softDeleteQuotation(Long quotationId);
}
