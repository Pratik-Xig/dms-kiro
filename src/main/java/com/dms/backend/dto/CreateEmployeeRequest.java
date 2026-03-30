package com.dms.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Request body for creating an employee profile.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateEmployeeRequest {

    @NotNull(message = "User ID must not be null")
    private Long userId;

    @NotNull(message = "Dealer ID must not be null")
    private Long dealerId;

    @NotBlank(message = "Employee code must not be blank")
    @Size(max = 50, message = "Employee code must not exceed 50 characters")
    private String employeeCode;

    @Size(max = 100, message = "Designation must not exceed 100 characters")
    private String designation;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    private Long reportingManagerEmployeeId;

    private LocalDate joiningDate;
}
