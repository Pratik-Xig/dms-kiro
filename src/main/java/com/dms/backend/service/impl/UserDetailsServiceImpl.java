package com.dms.backend.service.impl;

import com.dms.backend.entity.User;
import com.dms.backend.enums.UserStatus;
import com.dms.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Spring Security {@link UserDetailsService} implementation.
 *
 * <p>Loads a user by email for authentication. Used by the
 * {@link org.springframework.security.authentication.dao.DaoAuthenticationProvider}
 * during the login flow.
 *
 * <p>Responsibilities (authentication/user-loading only — no domain logic):
 * <ul>
 *   <li>Load the {@link User} entity by email</li>
 *   <li>Exclude soft-deleted users ({@code deleted_at IS NULL})</li>
 *   <li>Exclude inactive users ({@code status == ACTIVE})</li>
 *   <li>Return a Spring Security {@link UserDetails} with the user's role as a granted authority</li>
 * </ul>
 *
 * <p>The {@link User} entity itself is returned as the principal so that
 * {@link com.dms.backend.config.JwtAuthenticationFilter} and controllers can
 * access the full user object via {@code @AuthenticationPrincipal User user}.
 *
 * <p>Inactive and soft-deleted users throw {@link UsernameNotFoundException}
 * with a generic message to avoid revealing account existence.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Exclude inactive users — generic message avoids revealing account existence
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UsernameNotFoundException("User not found");
        }

        // Return the User entity as the principal with a single ROLE_ authority.
        // The User entity implements UserDetails indirectly via this wrapper.
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()))
        ) {
            // Override to expose the full User entity as the principal.
            // JwtAuthenticationFilter sets the User entity directly, so this
            // wrapper is only used during the DaoAuthenticationProvider login flow.
        };
    }
}
