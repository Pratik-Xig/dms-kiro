package com.dms.backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for assigning a lead.
 */
@Getter
@Setter
@NoArgsConstructor
public class AssignLeadRequest {

    @NotNull(message = "Assigned employee id must not be null")
    private Long assignedEmployeeId;
}
