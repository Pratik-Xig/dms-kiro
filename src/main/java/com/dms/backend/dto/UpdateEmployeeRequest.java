package com.dms.backend.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for updating mutable employee fields.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateEmployeeRequest {

    @Size(max = 100, message = "Designation must not exceed 100 characters")
    private String designation;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    private Long reportingManagerEmployeeId;
}
