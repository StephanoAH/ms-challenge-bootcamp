package com.pragma.bootcamp.application.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bootcampOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("— Bootcamp Microservice API")
                        .description("Reactive microservice for managing bootcamps (HU 4, HU 5, HU 6).")
                        .version("1.0.0"));
    }
}
