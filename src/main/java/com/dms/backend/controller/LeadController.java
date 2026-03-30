package com.dms.backend.controller;

import com.dms.backend.dto.ApiResponse;
import com.dms.backend.dto.AssignLeadRequest;
import com.dms.backend.dto.ChangeLeadStageRequest;
import com.dms.backend.dto.CreateLeadRequest;
import com.dms.backend.dto.LeadFilterRequest;
import com.dms.backend.dto.LeadResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateLeadRequest;
import com.dms.backend.service.LeadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Lead-domain controller.
 *
 * <p>Thin controller: validate request, delegate to service, return ApiResponse.
 */
@RestController
@RequestMapping("/api/v1/leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadService leadService;

    @PostMapping
    public ResponseEntity<ApiResponse<LeadResponse>> createLead(
            @Valid @RequestBody CreateLeadRequest request) {
        LeadResponse response = leadService.createLead(request);
        return ResponseEntity.ok(ApiResponse.success("Lead created", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LeadResponse>> updateLead(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLeadRequest request) {
        LeadResponse response = leadService.updateLead(id, request);
        return ResponseEntity.ok(ApiResponse.success("Lead updated", response));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<LeadResponse>> assignLead(
            @PathVariable Long id,
            @Valid @RequestBody AssignLeadRequest request) {
        LeadResponse response = leadService.assignLead(id, request);
        return ResponseEntity.ok(ApiResponse.success("Lead assigned", response));
    }

    @PatchMapping("/{id}/stage")
    public ResponseEntity<ApiResponse<LeadResponse>> changeLeadStage(
            @PathVariable Long id,
            @Valid @RequestBody ChangeLeadStageRequest request) {
        LeadResponse response = leadService.changeLeadStage(id, request);
        return ResponseEntity.ok(ApiResponse.success("Lead stage updated", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> softDeleteLead(@PathVariable Long id) {
        leadService.softDeleteLead(id);
        return ResponseEntity.ok(ApiResponse.success("Lead deleted", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LeadResponse>> findLeadById(@PathVariable Long id) {
        LeadResponse response = leadService.findLeadById(id);
        return ResponseEntity.ok(ApiResponse.success("Lead retrieved", response));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<LeadResponse>>> searchLeads(
            @Valid @RequestBody LeadFilterRequest request) {
        PagedResponse<LeadResponse> response = leadService.searchLeads(request);
        return ResponseEntity.ok(ApiResponse.paged("Leads retrieved", response));
    }
}
