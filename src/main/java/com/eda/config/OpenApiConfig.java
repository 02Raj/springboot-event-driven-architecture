package com.eda.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Event-Driven Architecture (EDA) Demo API")
                        .version("1.0.0")
                        .description("API documentation for the Spring Boot Event-Driven Architecture (EDA) application. You can test user registration, order placement, order cancellation, and event log tracking directly from this Swagger UI.")
                        .contact(new Contact()
                                .name("EDA Team")
                                .email("support@eda.com")));
    }
}
