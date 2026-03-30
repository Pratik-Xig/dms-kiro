package com.dms.backend.util;

import com.dms.backend.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Utility for extracting the authenticated user's context from the Spring Security context.
 *
 * <p>Used by service implementations to perform dealer isolation checks and
 * to identify the actor for audit log entries.
 *
 * <p>Full documentation and additional methods in Task 25.
 */
@Component
public class RequestContextUtil {

    /**
     * Returns the authenticated user's ID.
     *
     * @return user ID, or {@code null} if not authenticated
     */
    public Long getCurrentUserIdSafe() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof User user)) {
            return null;
        }
        return user.getId();
    }

    /**
     * Returns the authenticated user's ID.
     *
     * @throws IllegalStateException if not authenticated
     */
    public Long getCurrentUserId() {
        Long id = getCurrentUserIdSafe();
        if (id == null) {
            throw new IllegalStateException("No authenticated user in security context");
        }
        return id;
    }

    /**
     * Returns the authenticated user's role name.
     *
     * @return role name (e.g., "ADMIN"), or {@code null} if not authenticated
     */
    public String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof User user)) {
            return null;
        }
        return user.getRole().getName();
    }

    /**
     * Returns the authenticated user's dealer ID.
     *
     * @return dealer ID, or {@code null} for ADMIN users or unauthenticated requests
     */
    public Long getCurrentUserDealerId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof User user)) {
            return null;
        }
        return user.getDealer() != null ? user.getDealer().getId() : null;
    }

    /**
     * Returns the full authenticated {@link User} principal.
     *
     * @return the authenticated user, or {@code null} if not authenticated
     */
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof User user)) {
            return null;
        }
        return user;
    }
}
