package com.dms.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * DMS Backend — Dealer Management System
 *
 * Entry point for the Spring Boot application.
 * Runs on port 8085 (configured via SERVER_PORT env var or application.yml).
 * Caching is enabled via @EnableCaching in CacheConfig.
 * AppProperties is registered via @ConfigurationPropertiesScan.
 */
@SpringBootApplication
@ConfigurationPropertiesScan("com.dms.backend.config")
public class DmsBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(DmsBackendApplication.class, args);
    }
}
