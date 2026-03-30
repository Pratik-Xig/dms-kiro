package com.dms.backend.dto;

import com.dms.backend.enums.UserStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Filter request for POST user list endpoints.
 *
 * <p>Extends {@link BaseFilterRequest} for page/size/sort and adds
 * user-domain specific filters only.
 */
@Getter
@Setter
@NoArgsConstructor
public class UserFilterRequest extends BaseFilterRequest {

    /** Optional role filter. */
    private Long roleId;

    /** Optional status filter. */
    private UserStatus status;

    /**
     * Optional dealer filter.
     * Service-layer dealer-isolation rules may override this for DEALER users.
     */
    private Long dealerId;
}
