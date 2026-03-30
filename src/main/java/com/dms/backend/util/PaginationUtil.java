package com.dms.backend.util;

import com.dms.backend.dto.BaseFilterRequest;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.enums.SortDirection;
import com.dms.backend.exception.BusinessRuleException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/**
 * Stateless utility for pagination and sort field validation.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Validate {@code sortField} against a module-specific whitelist</li>
 *   <li>Convert a {@link BaseFilterRequest} to a Spring Data {@link Pageable}</li>
 *   <li>Convert a Spring Data {@link Page} to a {@link PagedResponse}</li>
 * </ul>
 *
 * <p>This utility does NOT build queries, construct predicates, or contain
 * any business logic. It is purely a pagination/sort helper.
 */
public final class PaginationUtil {

    private PaginationUtil() {
        // Utility class — no instantiation
    }

    /**
     * Converts a {@link BaseFilterRequest} to a Spring Data {@link Pageable}.
     *
     * <p>Validates the {@code sortField} against the provided whitelist.
     * If {@code sortField} is null, an unsorted {@link Pageable} is returned.
     * If {@code sortField} is not in the whitelist, a {@link BusinessRuleException}
     * is thrown (results in HTTP 400).
     *
     * @param filter           the filter request containing page, size, sortField, sortDirection
     * @param allowedSortFields the set of valid sort field names for this module
     * @return a configured {@link Pageable}
     * @throws BusinessRuleException if sortField is not in the whitelist
     */
    public static Pageable toPageable(BaseFilterRequest filter, Set<String> allowedSortFields) {
        if (filter.getSortField() == null || filter.getSortField().isBlank()) {
            return PageRequest.of(filter.getPage(), filter.getSize());
        }

        String sortField = filter.getSortField().trim();

        if (!allowedSortFields.contains(sortField)) {
            throw new BusinessRuleException(
                    "Invalid sort field: '" + sortField + "'. Allowed values: " + allowedSortFields);
        }

        Sort.Direction direction = filter.getSortDirection() == SortDirection.DESC
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        return PageRequest.of(filter.getPage(), filter.getSize(),
                Sort.by(direction, sortField));
    }

    /**
     * Converts a Spring Data {@link Page} to a {@link PagedResponse}.
     *
     * @param page the Spring Data page result
     * @param <T>  the element type
     * @return a populated {@link PagedResponse}
     */
    public static <T> PagedResponse<T> toPagedResponse(Page<T> page) {
        return PagedResponse.of(page);
    }
}
