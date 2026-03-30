package com.dms.backend.controller;

import com.dms.backend.dto.AcceptQuotationRequest;
import com.dms.backend.dto.ApiResponse;
import com.dms.backend.dto.CreateQuotationRequest;
import com.dms.backend.dto.QuotationFilterRequest;
import com.dms.backend.dto.QuotationResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.RejectQuotationRequest;
import com.dms.backend.dto.UpdateQuotationRequest;
import com.dms.backend.service.QuotationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Quotation-domain controller.
 *
 * <p>Thin controller: validate request, delegate to service, return ApiResponse.
 */
@RestController
@RequestMapping("/api/v1/quotations")
@RequiredArgsConstructor
public class QuotationController {

    private final QuotationService quotationService;

    @PostMapping
    public ResponseEntity<ApiResponse<QuotationResponse>> createQuotation(
            @Valid @RequestBody CreateQuotationRequest request) {
        QuotationResponse response = quotationService.createQuotation(request);
        return ResponseEntity.ok(ApiResponse.success("Quotation created", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<QuotationResponse>> updateQuotation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateQuotationRequest request) {
        QuotationResponse response = quotationService.updateQuotation(id, request);
        return ResponseEntity.ok(ApiResponse.success("Quotation updated", response));
    }

    @PatchMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<QuotationResponse>> acceptQuotation(
            @PathVariable Long id,
            @Valid @RequestBody AcceptQuotationRequest request) {
        QuotationResponse response = quotationService.acceptQuotation(id, request);
        return ResponseEntity.ok(ApiResponse.success("Quotation accepted", response));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<QuotationResponse>> rejectQuotation(
            @PathVariable Long id,
            @Valid @RequestBody RejectQuotationRequest request) {
        QuotationResponse response = quotationService.rejectQuotation(id, request);
        return ResponseEntity.ok(ApiResponse.success("Quotation rejected", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> softDeleteQuotation(@PathVariable Long id) {
        quotationService.softDeleteQuotation(id);
        return ResponseEntity.ok(ApiResponse.success("Quotation deleted", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuotationResponse>> findQuotationById(@PathVariable Long id) {
        QuotationResponse response = quotationService.findQuotationById(id);
        return ResponseEntity.ok(ApiResponse.success("Quotation retrieved", response));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<QuotationResponse>>> searchQuotations(
            @Valid @RequestBody QuotationFilterRequest request) {
        PagedResponse<QuotationResponse> response = quotationService.searchQuotations(request);
        return ResponseEntity.ok(ApiResponse.paged("Quotations retrieved", response));
    }
}
