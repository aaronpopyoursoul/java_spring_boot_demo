package com.example.financial.insurance.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI insuranceOpenApi() {
    return new OpenAPI()
        .info(new Info()
            .title("Financial Life Insurance API")
            .description("JWT-protected life insurance policy application service. Login via /api/v1/auth/login, then call protected APIs with Authorization: Bearer <token>. APPLICANT may create/query/update; REVIEWER may query/review.")
            .version("v1"))
        .components(new Components().addSecuritySchemes(BEARER_SCHEME,
            new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Paste JWT access token returned by /api/v1/auth/login.")))
        ;
    }
}