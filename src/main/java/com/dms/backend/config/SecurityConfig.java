package com.dms.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security configuration.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>BCrypt {@link PasswordEncoder} bean (strength 12)</li>
 *   <li>{@link AuthenticationManager} bean</li>
 *   <li>Full {@link SecurityFilterChain}: CORS, CSRF disabled, STATELESS sessions,
 *       JWT filter registration, permit list, 401/403 handlers</li>
 *   <li>Strict {@link CorsConfigurationSource} — no wildcards, origins from config</li>
 * </ul>
 *
 * <p>The {@code JwtAuthenticationFilter} (Task 9) is injected here and registered
 * before {@link UsernamePasswordAuthenticationFilter}. It is a {@code @Component}
 * resolved by Spring at runtime — no circular dependency.
 *
 * <p>The {@code UserDetailsService} implementation (Task 26) is auto-detected by
 * Spring Security's {@link AuthenticationConfiguration} — no explicit wiring needed here.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AppProperties appProperties;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;

    /**
     * Forward reference to {@code JwtAuthenticationFilter} (implemented in Task 9).
     * Declared as a field injection via constructor to avoid a circular dependency
     * with {@code UserRepository} → {@code UserDetailsServiceImpl} → {@code SecurityConfig}.
     *
     * <p>Spring resolves this lazily — the filter bean is created after all
     * repository and service beans are ready.
     */
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // -------------------------------------------------------------------------
    // Security Filter Chain
    // -------------------------------------------------------------------------

    /**
     * Configures the main security filter chain.
     *
     * <p>Policy decisions:
     * <ul>
     *   <li>CSRF disabled — stateless JWT API, no browser session</li>
     *   <li>Session policy STATELESS — no {@code HttpSession} created or used</li>
     *   <li>Default deny — {@code anyRequest().authenticated()} catches everything
     *       not in the explicit permit list</li>
     *   <li>JWT filter runs before {@link UsernamePasswordAuthenticationFilter}</li>
     * </ul>
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF is not needed for stateless JWT APIs
            .csrf(AbstractHttpConfigurer::disable)

            // CORS — strict whitelist from AppProperties, no wildcards
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // No server-side session — every request must carry a valid JWT
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Permit list — only these paths are accessible without authentication
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/v1/auth/login",
                    "/api/v1/auth/refresh"
                ).permitAll()
                // Swagger UI — permitted in dev profile; disabled in prod via springdoc config
                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/v3/api-docs"
                ).permitAll()
                // Default deny — everything else requires a valid JWT
                .anyRequest().authenticated()
            )

            // Custom 401 and 403 handlers — return ApiResponse-shaped JSON
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(customAccessDeniedHandler)
            )

            // JWT filter runs before the standard username/password filter
            .addFilterBefore(jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // -------------------------------------------------------------------------
    // CORS
    // -------------------------------------------------------------------------

    /**
     * Strict CORS configuration.
     *
     * <p>Allowed origins are read from {@code app.cors.allowed-origins} (env var
     * {@code CORS_ALLOWED_ORIGINS}). Wildcards are never permitted.
     * {@code allowCredentials = true} is required to support the HttpOnly
     * refresh token cookie.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Origins from config — no wildcards
        config.setAllowedOrigins(appProperties.getCors().getAllowedOrigins());

        // Standard REST methods
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Headers needed for JWT Bearer token and JSON content
        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With"
        ));

        // Required for HttpOnly refresh token cookie to be sent cross-origin
        config.setAllowCredentials(true);

        // Cache preflight response for 1 hour
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    // -------------------------------------------------------------------------
    // Authentication beans
    // -------------------------------------------------------------------------

    /**
     * BCrypt password encoder with strength 12.
     *
     * <p>Injected into {@code UserServiceImpl} for password hashing and into
     * the {@code DaoAuthenticationProvider} (auto-configured by Spring Security)
     * for login credential verification.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Exposes the {@link AuthenticationManager} as a Spring bean.
     *
     * <p>Spring Boot's {@link AuthenticationConfiguration} builds the manager
     * from the auto-detected {@code UserDetailsServiceImpl} and the BCrypt
     * {@link PasswordEncoder} bean above.
     *
     * <p>Injected into {@code AuthServiceImpl} to authenticate login requests.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
