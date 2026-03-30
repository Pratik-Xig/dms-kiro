package com.dms.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles unauthenticated requests to protected endpoints.
 *
 * <p>Invoked by Spring Security when a request reaches a protected endpoint
 * without a valid JWT. Returns HTTP 401 with an {@code ApiResponse}-shaped
 * JSON body written directly to the response output stream.
 *
 * <p>The response shape matches the auth error shape defined in the design:
 * <pre>
 * {
 *   "success": false,
 *   "message": "Authentication required",
 *   "data": null,
 *   "errors": null,
 *   "timestamp": "..."
 * }
 * </pre>
 *
 * <p>Logs at WARN level: request path, HTTP method, and reason.
 * Never logs passwords or token values.
 */
@Slf4j
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final ObjectMapper MAPPER = buildObjectMapper();

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        log.warn("Unauthenticated access attempt — method: {}, path: {}, reason: {}",
                request.getMethod(),
                request.getRequestURI(),
                authException.getMessage());

        writeErrorResponse(response, HttpStatus.UNAUTHORIZED, "Authentication required");
    }

    /**
     * Writes a JSON error response directly to the servlet response output stream.
     * Used by both this entry point and {@link JwtAuthenticationFilter} for
     * consistent 401 responses from the filter chain.
     */
    public static void writeErrorResponse(HttpServletResponse response,
                                          HttpStatus status,
                                          String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("message", message);
        body.put("data", null);
        body.put("errors", null);
        body.put("timestamp", Instant.now().toString());

        MAPPER.writeValue(response.getOutputStream(), body);
    }

    private static ObjectMapper buildObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
