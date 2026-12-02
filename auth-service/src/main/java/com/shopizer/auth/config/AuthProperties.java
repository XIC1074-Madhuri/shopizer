package com.shopizer.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Environment-driven settings (see application.yml and .env.example).
 */
@ConfigurationProperties(prefix = "auth")
public record AuthProperties(String jwkSetUri, String jwtIssuer) {
}
