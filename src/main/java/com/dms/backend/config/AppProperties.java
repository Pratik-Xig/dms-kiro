package com.dms.backend.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Strongly-typed binding for all {@code app.*} configuration properties.
 *
 * <p>All required fields are annotated with {@code @NotBlank} / {@code @NotNull}.
 * If a required environment variable is absent at startup, Spring will fail fast
 * with a descriptive {@code BindValidationException} identifying the missing property.
 *
 * <p>No secret or password literal may appear in any committed source file.
 * All sensitive values must be supplied via environment variables.
 */
@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    @Valid @NotNull private Jwt jwt = new Jwt();
    @Valid @NotNull private RefreshToken refreshToken = new RefreshToken();
    @Valid @NotNull private Cors cors = new Cors();
    @Valid @NotNull private FileStorage fileStorage = new FileStorage();
    @Valid @NotNull private Cache cache = new Cache();
    @Valid @NotNull private CookieProps cookie = new CookieProps();

    // -------------------------------------------------------------------------
    // JWT
    // -------------------------------------------------------------------------

    @Getter
    @Setter
    public static class Jwt {

        /** HMAC-SHA256 signing secret. Min 32 chars. Set via JWT_SECRET env var. */
        @NotBlank(message = "app.jwt.secret must not be blank — set the JWT_SECRET environment variable")
        private String secret;

        /** Access token lifetime in ms. Default: 900000 (15 min). */
        @Min(value = 60000, message = "app.jwt.expiry-ms must be at least 60000 ms (1 minute)")
        private long expiryMs = 900_000L;
    }

    // -------------------------------------------------------------------------
    // Refresh Token
    // -------------------------------------------------------------------------

    @Getter
    @Setter
    public static class RefreshToken {

        /** Refresh token lifetime in ms. Default: 604800000 (7 days). */
        @Min(value = 3600000, message = "app.refresh-token.expiry-ms must be at least 3600000 ms (1 hour)")
        private long expiryMs = 604_800_000L;
    }

    // -------------------------------------------------------------------------
    // CORS
    // -------------------------------------------------------------------------

    @Getter
    @Setter
    public static class Cors {

        /**
         * Allowed frontend origins. No wildcards permitted.
         * Set via CORS_ALLOWED_ORIGINS env var (comma-separated).
         */
        @NotEmpty(message = "app.cors.allowed-origins must not be empty — set the CORS_ALLOWED_ORIGINS environment variable")
        private List<String> allowedOrigins;
    }

    // -------------------------------------------------------------------------
    // File Storage
    // -------------------------------------------------------------------------

    @Getter
    @Setter
    public static class FileStorage {

        /** Absolute path for local file storage root. Set via FILE_STORAGE_PATH env var. */
        @NotBlank(message = "app.file-storage.base-path must not be blank — set the FILE_STORAGE_PATH environment variable")
        private String basePath;

        /** Maximum upload size in bytes. Default: 10 MB. */
        @Min(value = 1024, message = "app.file-storage.max-size-bytes must be at least 1024 bytes")
        private long maxSizeBytes = 10_485_760L;

        /** Allowed MIME types. Default: PDF, JPEG, PNG, WEBP. */
        @NotEmpty(message = "app.file-storage.allowed-mime-types must not be empty")
        private List<String> allowedMimeTypes = List.of(
                "application/pdf", "image/jpeg", "image/png", "image/webp");
    }

    // -------------------------------------------------------------------------
    // Cache
    // -------------------------------------------------------------------------

    @Getter
    @Setter
    public static class Cache {

        @Valid @NotNull private CacheSpec menus       = new CacheSpec(50,  600);
        @Valid @NotNull private CacheSpec codeMaster  = new CacheSpec(200, 1800);
        @Valid @NotNull private CacheSpec permissions = new CacheSpec(20,  600);
    }

    @Getter
    @Setter
    public static class CacheSpec {

        @Min(value = 1, message = "Cache max-size must be at least 1")
        private int maxSize;

        @Min(value = 1, message = "Cache ttl-seconds must be at least 1")
        private int ttlSeconds;

        public CacheSpec() {}

        public CacheSpec(int maxSize, int ttlSeconds) {
            this.maxSize = maxSize;
            this.ttlSeconds = ttlSeconds;
        }
    }

    // -------------------------------------------------------------------------
    // Cookie (refresh token cookie settings)
    // Named CookieProps to avoid collision with jakarta.servlet.http.Cookie
    // -------------------------------------------------------------------------

    @Getter
    @Setter
    public static class CookieProps {

        /**
         * Whether to set the {@code Secure} flag on the refresh token cookie.
         *
         * <p>Set to {@code true} in production (HTTPS only).
         * Set to {@code false} in dev to allow plain HTTP on localhost.
         * Configured via {@code app.cookie.secure} in the active profile YAML.
         */
        private boolean secure = true;

        /**
         * Value of the {@code SameSite} attribute on the refresh token cookie.
         *
         * <p>{@code Strict} — for same-origin or same-site deployments (dev, single-domain prod).
         * {@code Lax}    — for cross-subdomain production deployments
         *                  (e.g., app.example.com → api.example.com).
         * Configured via {@code app.cookie.same-site} in the active profile YAML.
         */
        private String sameSite = "Strict";
    }
}
