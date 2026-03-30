package com.dms.backend.dto;

import com.dms.backend.enums.UserStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for changing a user's status.
 */
@Getter
@Setter
@NoArgsConstructor
public class ChangeUserStatusRequest {

    @NotNull(message = "Status must not be null")
    private UserStatus status;
}
