package com.pageturner.bookstore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI bookstoreOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Pageturner Bookstore API")
                .version("0.1.0")
                .description("REST API for the Pageturner online bookstore. "
                        + "Card numbers, expiry dates and CVVs are never accepted or stored by this API."));
    }
}
