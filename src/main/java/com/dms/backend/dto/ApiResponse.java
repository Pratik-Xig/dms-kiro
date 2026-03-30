package com.dms.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

/**
 * Unified API response wrapper used by all controllers.
 *
 * <p>Supports exactly five response shapes using the same class with nullable fields:
 * <ol>
 *   <li>Normal success   — {@code success=true, data=T, errors=null}</li>
 *   <li>Paginated success — {@code success=true, data=PagedResponse<T>, errors=null}</li>
 *   <li>Validation error — {@code success=false, data=null, errors=[FieldError...]}</li>
 *   <li>Business error   — {@code success=false, data=null, errors=null}</li>
 *   <li>Auth error       — {@code success=false, data=null, errors=null}</li>
 * </ol>
 *
 * <p>Separate classes for different shapes are prohibited.
 * Use the static factory methods to construct responses consistently.
 *
 * <p>Full Javadoc and additional factory methods added in Task 19.
 */
@Getter
@JsonInclude(JsonInclude.Include.ALWAYS)
public class ApiResponse<T> {

    private final boolean success;
    private final String message;
    private final T data;
    private final List<FieldError> errors;
    private final String timestamp;

    private ApiResponse(boolean success, String message, T data, List<FieldError> errors) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.errors = errors;
        this.timestamp = Instant.now().toString();
    }

    /** Normal success response. */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, null);
    }

    /** Paginated success response. */
    public static <T> ApiResponse<T> paged(String message, T pagedData) {
        return new ApiResponse<>(true, message, pagedData, null);
    }

    /** Validation error response (HTTP 400). */
    public static <T> ApiResponse<T> validationError(String message, List<FieldError> errors) {
        return new ApiResponse<>(false, message, null, errors);
    }

    /** Business/rule error or auth error response (HTTP 4xx/5xx). */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, null);
    }

    /** Field-level validation error detail. */
    @Getter
    public static class FieldError {
        private final String field;
        private final String message;

        public FieldError(String field, String message) {
            this.field = field;
            this.message = message;
        }
    }
}
