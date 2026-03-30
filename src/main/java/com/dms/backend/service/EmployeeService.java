package com.dms.backend.service;

import com.dms.backend.dto.ChangeEmployeeUserStatusRequest;
import com.dms.backend.dto.CreateEmployeeRequest;
import com.dms.backend.dto.EmployeeFilterRequest;
import com.dms.backend.dto.EmployeeResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateEmployeeRequest;

/**
 * Contract for employee-domain operations.
 */
public interface EmployeeService {

    EmployeeResponse createEmployee(CreateEmployeeRequest request);

    EmployeeResponse updateEmployee(Long employeeId, UpdateEmployeeRequest request);

    EmployeeResponse changeEmployeeUserStatus(Long employeeId, ChangeEmployeeUserStatusRequest request);

    void softDeleteEmployee(Long employeeId);

    EmployeeResponse findEmployeeById(Long employeeId);

    PagedResponse<EmployeeResponse> searchEmployees(EmployeeFilterRequest request);

    EmployeeResponse findMyEmployeeProfile();
}
