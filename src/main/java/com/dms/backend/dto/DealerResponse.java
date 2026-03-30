package com.dms.backend.dto;

import com.dms.backend.enums.DealerStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO for dealer data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DealerResponse {
    private Long id;
    private String code;
    private String name;
    private String address;
    private String contactEmail;
    private String contactPhone;
    private DealerStatus status;
    private String createdAt;
}
