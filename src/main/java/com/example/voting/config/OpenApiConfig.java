package com.example.voting.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configures OpenAPI metadata exposed by Swagger UI. */
@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI votingOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Voting API")
                .version("v1")
                .description("API REST para pautas, sessões e votos; inclui endpoints de composição de telas mobile."));
    }
}
