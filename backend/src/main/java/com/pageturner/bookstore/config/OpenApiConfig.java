package com.pageturner.bookstore.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Swagger metadata + the "Authorize" button for bearer tokens (log in via /api/auth/login, paste the token). */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Pageturner Bookstore API",
        version = "0.1.0",
        description = "REST API for the Pageturner online bookstore. "
                + "Card numbers, expiry dates and CVVs are never accepted or stored by this API."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
