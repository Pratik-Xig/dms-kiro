package com.dms.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Handles authorization failures for authenticated users.
 *
 * <p>Invoked by Spring Security when an authenticated user attempts to access
 * a resource for which their role has no permission. Returns HTTP 403 with an
 * {@code ApiResponse}-shaped JSON body written directly to the response output stream.
 *
 * <p>The response shape matches the auth error shape defined in the design:
 * <pre>
 * {
 *   "success": false,
 *   "message": "Access denied",
 *   "data": null,
 *   "errors": null,
 *   "timestamp": "..."
 * }
 * </pre>
 *
 * <p>Logs at WARN level: request path, HTTP method, and reason.
 * Never logs passwords or token values.
 *
 * <p>Reuses {@link JwtAuthenticationEntryPoint#writeErrorResponse} for consistent
 * JSON serialization across all security-layer error responses.
 */
@Slf4j
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        log.warn("Access denied — method: {}, path: {}, reason: {}",
                request.getMethod(),
                request.getRequestURI(),
                accessDeniedException.getMessage());

        JwtAuthenticationEntryPoint.writeErrorResponse(
                response,
                HttpStatus.FORBIDDEN,
                "Access denied"
        );
    }
}
