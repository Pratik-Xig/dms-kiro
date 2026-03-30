package com.dms.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Request body for creating a customer.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateCustomerRequest {

    /** Optional for non-admin actors; service resolves/validates dealer scope. */
    private Long dealerId;

    private Long assignedEmployeeId;

    @Size(max = 50, message = "Customer code must not exceed 50 characters")
    private String customerCode;

    @NotBlank(message = "Full name must not be blank")
    @Size(max = 200, message = "Full name must not exceed 200 characters")
    private String fullName;

    @NotBlank(message = "Mobile number must not be blank")
    @Size(max = 20, message = "Mobile number must not exceed 20 characters")
    private String mobileNumber;

    @Size(max = 20, message = "Alternate mobile number must not exceed 20 characters")
    private String alternateMobileNumber;

    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    private LocalDate dateOfBirth;

    @Size(max = 20, message = "Gender must not exceed 20 characters")
    private String gender;

    @Size(max = 300, message = "Address line 1 must not exceed 300 characters")
    private String addressLine1;

    @Size(max = 300, message = "Address line 2 must not exceed 300 characters")
    private String addressLine2;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;

    @Size(max = 20, message = "Pincode must not exceed 20 characters")
    private String pincode;

    @Size(max = 100, message = "Source must not exceed 100 characters")
    private String source;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
}
