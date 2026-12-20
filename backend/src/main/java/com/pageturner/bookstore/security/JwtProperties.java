package com.pageturner.bookstore.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Bound from {@code app.jwt.*}. An empty secret means "generate a random one at startup" (dev only). */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Duration ttl) {
}
