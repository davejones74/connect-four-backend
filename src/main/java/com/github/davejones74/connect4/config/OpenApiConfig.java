package com.github.davejones74.connect4.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Connect4 Backend API",
                version = "1.0.0",
                description = "REST API for persisting Connect4 games and their gameboards"
        )
)
public class OpenApiConfig {
}
