package com.retail.loyality.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param passwordHash BCrypt hash of the password
 */
@ConfigurationProperties("admin")
public record AdminProperties(String username, String passwordHash) {
}
