package com.dms.backend.controller;

import com.dms.backend.dto.ApiResponse;
import com.dms.backend.dto.ChangeEmployeeUserStatusRequest;
import com.dms.backend.dto.CreateEmployeeRequest;
import com.dms.backend.dto.EmployeeFilterRequest;
import com.dms.backend.dto.EmployeeResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateEmployeeRequest;
import com.dms.backend.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Employee-domain controller.
 *
 * <p>Thin controller: validates request, delegates to service, returns ApiResponse.
 */
@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeResponse response = employeeService.createEmployee(request);
        return ResponseEntity.ok(ApiResponse.success("Employee created", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEmployeeRequest request) {
        EmployeeResponse response = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(ApiResponse.success("Employee updated", response));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<EmployeeResponse>> changeEmployeeUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeEmployeeUserStatusRequest request) {
        EmployeeResponse response = employeeService.changeEmployeeUserStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Employee user status changed", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> softDeleteEmployee(@PathVariable Long id) {
        employeeService.softDeleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.success("Employee deleted", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> findEmployeeById(@PathVariable Long id) {
        EmployeeResponse response = employeeService.findEmployeeById(id);
        return ResponseEntity.ok(ApiResponse.success("Employee retrieved", response));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeResponse>>> searchEmployees(
            @Valid @RequestBody EmployeeFilterRequest request) {
        PagedResponse<EmployeeResponse> response = employeeService.searchEmployees(request);
        return ResponseEntity.ok(ApiResponse.paged("Employees retrieved", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeResponse>> findMyEmployeeProfile() {
        EmployeeResponse response = employeeService.findMyEmployeeProfile();
        return ResponseEntity.ok(ApiResponse.success("Employee profile retrieved", response));
    }
}
