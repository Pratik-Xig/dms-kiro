package com.dms.backend.controller;

import com.dms.backend.dto.ApiResponse;
import com.dms.backend.dto.AssignCustomerRequest;
import com.dms.backend.dto.CreateCustomerRequest;
import com.dms.backend.dto.CustomerFilterRequest;
import com.dms.backend.dto.CustomerResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateCustomerRequest;
import com.dms.backend.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Customer-domain controller.
 *
 * <p>Thin controller: validate request, delegate to service, return ApiResponse.
 */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity.ok(ApiResponse.success("Customer created", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCustomerRequest request) {
        CustomerResponse response = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(ApiResponse.success("Customer updated", response));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<CustomerResponse>> assignCustomer(
            @PathVariable Long id,
            @Valid @RequestBody AssignCustomerRequest request) {
        CustomerResponse response = customerService.assignCustomer(id, request);
        return ResponseEntity.ok(ApiResponse.success("Customer assigned", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> softDeleteCustomer(@PathVariable Long id) {
        customerService.softDeleteCustomer(id);
        return ResponseEntity.ok(ApiResponse.success("Customer deleted", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> findCustomerById(@PathVariable Long id) {
        CustomerResponse response = customerService.findCustomerById(id);
        return ResponseEntity.ok(ApiResponse.success("Customer retrieved", response));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<CustomerResponse>>> searchCustomers(
            @Valid @RequestBody CustomerFilterRequest request) {
        PagedResponse<CustomerResponse> response = customerService.searchCustomers(request);
        return ResponseEntity.ok(ApiResponse.paged("Customers retrieved", response));
    }
}
