package com.vetnova.catalogo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI catalogoOpenApi() {
        return new OpenAPI().info(new Info()
                .title("VetNova - API Catalogo")
                .description("CRUD de productos. Solo los productos activos se exponen a otros microservicios.")
                .version("1.0.0"));
    }
}
