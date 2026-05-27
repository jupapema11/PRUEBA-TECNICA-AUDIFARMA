package com.audifarma.clientes.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Clientes Microservice API")
                        .version("1.0.0")
                        .description("Microservicio para la gestión de clientes y sus direcciones - Audifarma")
                        .contact(new Contact()
                                .name("Audifarma")
                                .email("tech@audifarma.com.co"))
                        .license(new License()
                                .name("Audifarma Internal")
                                .url("https://www.audifarma.com.co")));
    }
}
