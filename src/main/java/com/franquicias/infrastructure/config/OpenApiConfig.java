package com.franquicias.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI franquiciasOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Franquicias API")
                        .description("API REST reactiva para administrar franquicias, sucursales y productos, incluyendo la consulta del producto con mayor stock por sucursal.")
                        .version("v1"));
    }
}
