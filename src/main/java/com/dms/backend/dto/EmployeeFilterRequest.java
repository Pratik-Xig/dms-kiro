package com.dms.backend.dto;

import com.dms.backend.enums.UserStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Filter request for employee search endpoints.
 */
@Getter
@Setter
@NoArgsConstructor
public class EmployeeFilterRequest extends BaseFilterRequest {

    private Long dealerId;

    private UserStatus userStatus;

    private String department;

    private String designation;
}
