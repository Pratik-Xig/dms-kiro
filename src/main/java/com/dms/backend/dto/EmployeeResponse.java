package com.dms.backend.dto;

import com.dms.backend.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO for employee profile.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private UserStatus userStatus;
    private Long dealerId;
    private String dealerName;
    private String employeeCode;
    private String designation;
    private String department;
    private Long reportingManagerEmployeeId;
    private String joiningDate;
    private String createdAt;
}
