package com.dms.backend.dto;

import com.dms.backend.enums.DealerStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for changing dealer status.
 */
@Getter
@Setter
@NoArgsConstructor
public class ChangeDealerStatusRequest {

    @NotNull(message = "Status must not be null")
    private DealerStatus status;
}
