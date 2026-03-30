package com.dms.backend.dto;

import com.dms.backend.enums.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for changing booking status.
 */
@Getter
@Setter
@NoArgsConstructor
public class ChangeBookingStatusRequest {

    @NotNull(message = "Booking status must not be null")
    private BookingStatus status;
}
