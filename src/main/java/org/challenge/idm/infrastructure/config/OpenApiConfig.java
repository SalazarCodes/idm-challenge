package org.challenge.idm.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Alumnos - IDM",
                version = "1.0",
                description = "Microservicio reactivo de gestion de alumnos."
        )
)
public class OpenApiConfig {
}
