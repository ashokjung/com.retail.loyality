package com.retail.loyality.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * @param secret   HS512 signing secret, at least 64 bytes; if blank a random one is generated at startup
 * @param validity how long a token can be used
 */
@ConfigurationProperties("jwt")
public record JwtProperties(@DefaultValue("") String secret, @DefaultValue("5h") Duration validity) {
}
