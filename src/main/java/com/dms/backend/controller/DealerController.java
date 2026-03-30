package com.dms.backend.controller;

import com.dms.backend.dto.ApiResponse;
import com.dms.backend.dto.ChangeDealerStatusRequest;
import com.dms.backend.dto.CreateDealerRequest;
import com.dms.backend.dto.DealerFilterRequest;
import com.dms.backend.dto.DealerResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateDealerRequest;
import com.dms.backend.service.DealerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Dealer-domain controller for Section 8 scope.
 *
 * <p>Thin controller: request validation, service delegation, ApiResponse wrapping.
 */
@RestController
@RequestMapping("/api/v1/dealers")
@RequiredArgsConstructor
public class DealerController {

    private final DealerService dealerService;

    @PostMapping
    public ResponseEntity<ApiResponse<DealerResponse>> createDealer(
            @Valid @RequestBody CreateDealerRequest request) {
        DealerResponse response = dealerService.createDealer(request);
        return ResponseEntity.ok(ApiResponse.success("Dealer created", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DealerResponse>> updateDealer(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDealerRequest request) {
        DealerResponse response = dealerService.updateDealer(id, request);
        return ResponseEntity.ok(ApiResponse.success("Dealer updated", response));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<DealerResponse>> changeDealerStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeDealerStatusRequest request) {
        DealerResponse response = dealerService.changeDealerStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Dealer status changed", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> softDeleteDealer(@PathVariable Long id) {
        dealerService.softDeleteDealer(id);
        return ResponseEntity.ok(ApiResponse.success("Dealer deleted", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DealerResponse>> findById(@PathVariable Long id) {
        DealerResponse response = dealerService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Dealer retrieved", response));
    }

    @PostMapping("/list")
    public ResponseEntity<ApiResponse<PagedResponse<DealerResponse>>> listDealers(
            @Valid @RequestBody DealerFilterRequest request) {
        PagedResponse<DealerResponse> response = dealerService.listDealers(request);
        return ResponseEntity.ok(ApiResponse.paged("Dealers retrieved", response));
    }
}
