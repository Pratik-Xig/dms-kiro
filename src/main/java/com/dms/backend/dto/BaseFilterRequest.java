package com.dms.backend.dto;

import com.dms.backend.enums.SortDirection;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

/**
 * Base class for all paginated list filter request DTOs.
 *
 * <p>Every module-specific filter DTO extends this class and adds its own
 * filter fields. No single generic filter DTO is used across unrelated modules.
 *
 * <p>Example:
 * <pre>
 * public class UserFilterRequest extends BaseFilterRequest {
 *     private Long roleId;
 *     private UserStatus status;
 * }
 * </pre>
 *
 * <p>The {@code sortField} value is validated against the module's own
 * sort field whitelist in {@link com.dms.backend.util.PaginationUtil}.
 */
@Getter
@Setter
public class BaseFilterRequest {

    /** Page number, 0-based. */
    @Min(value = 0, message = "Page number must be 0 or greater")
    private int page = 0;

    /**
     * Page size. Maximum 200 to prevent unbounded queries.
     * Minimum 1 to prevent empty page requests.
     */
    @Min(value = 1, message = "Page size must be at least 1")
    @Max(value = 200, message = "Page size must not exceed 200")
    private int size = 20;

    /**
     * Field name to sort by.
     * Must match a value in the module's sort field whitelist.
     * Nullable — if null, default sort order is applied.
     */
    private String sortField;

    /**
     * Sort direction. Defaults to ASC.
     * Nullable — if null, ASC is used.
     */
    private SortDirection sortDirection = SortDirection.ASC;
}
