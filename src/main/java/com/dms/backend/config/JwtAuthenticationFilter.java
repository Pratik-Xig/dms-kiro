package com.dms.backend.config;

import com.dms.backend.entity.Dealer;
import com.dms.backend.entity.User;
import com.dms.backend.enums.DealerStatus;
import com.dms.backend.enums.UserStatus;
import com.dms.backend.repository.DealerRepository;
import com.dms.backend.repository.UserRepository;
import com.dms.backend.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT authentication filter — runs once per request before
 * {@link org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter}.
 *
 * <p>Responsibilities (authentication and liveness only — no business authorization):
 * <ol>
 *   <li>Extract Bearer token from {@code Authorization} header</li>
 *   <li>Validate JWT signature and expiry via {@link JwtService}</li>
 *   <li>Load {@link User} from DB by ID extracted from token claims</li>
 *   <li>Verify {@code user.status == ACTIVE} on every request (not only at login)</li>
 *   <li>If user has a {@code dealer_id}, verify {@code dealer.status == ACTIVE}</li>
 *   <li>Set {@link UsernamePasswordAuthenticationToken} in {@link SecurityContextHolder}</li>
 * </ol>
 *
 * <p>This filter does NOT perform business authorization (module/action permission checks
 * or dealer isolation). Those checks live in {@code ServiceImpl} classes via the
 * two-step authorization pattern.
 *
 * <p>Error responses use {@link JwtAuthenticationEntryPoint#writeErrorResponse} for
 * consistent JSON shape across the entire filter chain.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String AUTH_HEADER   = "Authorization";

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final DealerRepository dealerRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String token = extractBearerToken(request);

        // No token present — pass through; Spring Security will enforce authentication
        // via JwtAuthenticationEntryPoint if the endpoint requires it.
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // Step 1 — Validate JWT signature and expiry
        if (!jwtService.validateToken(token)) {
            log.warn("Invalid or expired JWT — path: {}", request.getRequestURI());
            JwtAuthenticationEntryPoint.writeErrorResponse(
                    response, HttpStatus.UNAUTHORIZED, "Invalid or expired token");
            return;
        }

        // Step 2 — Load user from DB (not from token claims alone)
        Long userId = jwtService.extractUserId(token);
        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElse(null);

        // Step 3 — Runtime user status check (every request, not only login)
        if (user == null || user.getStatus() != UserStatus.ACTIVE) {
            log.warn("Rejected request — user {} is not active or not found — path: {}",
                    userId, request.getRequestURI());
            JwtAuthenticationEntryPoint.writeErrorResponse(
                    response, HttpStatus.UNAUTHORIZED, "Account is not active");
            return;
        }

        // Step 4 — Runtime dealer status check (every request, not only login)
        if (user.getDealer() != null) {
            Long dealerId = user.getDealer().getId();
            Dealer dealer = dealerRepository.findByIdAndDeletedAtIsNull(dealerId).orElse(null);

            if (dealer == null || dealer.getStatus() == DealerStatus.INACTIVE
                    || dealer.getStatus() == DealerStatus.SUSPENDED) {
                log.warn("Rejected request — dealer {} is not active — user: {} — path: {}",
                        dealerId, userId, request.getRequestURI());
                JwtAuthenticationEntryPoint.writeErrorResponse(
                        response, HttpStatus.FORBIDDEN, "Dealership is not active");
                return;
            }
        }

        // Step 5 — Set authentication in SecurityContext
        // GrantedAuthority uses "ROLE_" prefix convention expected by Spring Security
        String roleName = user.getRole().getName();
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + roleName))
                );
        authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    /**
     * Extracts the raw JWT string from the {@code Authorization: Bearer <token>} header.
     *
     * @return the token string, or {@code null} if the header is absent or malformed
     */
    private String extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader(AUTH_HEADER);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }
}
