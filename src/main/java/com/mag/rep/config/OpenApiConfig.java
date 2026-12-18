package com.mag.rep.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Test Prioritization Platform API",
        version = "1.0",
        description = "API for repository change analysis and test prioritization"
    )
)
public class OpenApiConfig {
}
