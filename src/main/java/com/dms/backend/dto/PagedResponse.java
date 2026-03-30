package com.dms.backend.dto;

import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Wrapper for paginated API responses.
 *
 * <p>Used as the {@code data} field in {@link ApiResponse} for list endpoints:
 * <pre>
 * ApiResponse.paged("Users retrieved", PagedResponse.of(page))
 * </pre>
 *
 * <p>Fields match the Spring Data {@link Page} contract so the frontend
 * can implement standard pagination controls without any transformation.
 */
@Getter
public class PagedResponse<T> {

    private final List<T> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    private PagedResponse(List<T> content, int page, int size,
                          long totalElements, int totalPages) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
    }

    /**
     * Constructs a {@code PagedResponse} from a Spring Data {@link Page}.
     *
     * @param page the Spring Data page result
     * @param <T>  the element type
     * @return a populated {@code PagedResponse}
     */
    public static <T> PagedResponse<T> of(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
