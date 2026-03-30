package com.dms.backend.dto;

import com.dms.backend.enums.UserStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for changing linked user status of an employee.
 */
@Getter
@Setter
@NoArgsConstructor
public class ChangeEmployeeUserStatusRequest {

    @NotNull(message = "Status must not be null")
    private UserStatus status;
}
