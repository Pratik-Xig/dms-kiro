package com.dms.backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for assigning a customer to an employee.
 */
@Getter
@Setter
@NoArgsConstructor
public class AssignCustomerRequest {

    @NotNull(message = "Assigned employee id must not be null")
    private Long assignedEmployeeId;
}
