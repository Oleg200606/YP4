package com.example.demo.config;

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
                        .title("SportNutrition Store API")
                        .version("1.0")
                        .description("REST API для интернет-магазина спортивного питания")
                        .contact(new Contact()
                                .name("Администратор")
                                .email("admin@sportnutrition.ru")));
    }
}