package com.invt.reservation.csv.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Reservation CSV API")
                .description("API for exporting flexibility reservation data in CSV format with optional aggregation")
                .version("1.0.0"));
    }
}