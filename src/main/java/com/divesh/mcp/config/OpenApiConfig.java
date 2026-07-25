package com.divesh.mcp.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI document metadata plus a global JWT bearer security scheme, so the
 * Swagger UI "Authorize" dialog can attach {@code Authorization: Bearer <token>}
 * to protected {@code /api/v1/**} calls (obtain a token via {@code /auth/login}).
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI sellerAnalyticsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Seller Analytics API")
                        .version("v1")
                        .description("Enterprise Seller Analytics platform. "
                                + "Authenticate at POST /auth/login, then click Authorize and paste the access token."))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME,
                        new SecurityScheme()
                                .name(BEARER_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
