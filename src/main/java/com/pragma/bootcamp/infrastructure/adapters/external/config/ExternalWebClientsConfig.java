package com.pragma.bootcamp.infrastructure.adapters.external.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class ExternalWebClientsConfig {

    @Bean
    public WebClient capabilityWebClient(
            WebClient.Builder builder,
            @Value("${services.capability.base-url:http://localhost:8082}") String baseUrl
    ) {
        return builder.baseUrl(baseUrl).build();
    }

    @Bean
    public WebClient reportWebClient(
            WebClient.Builder builder,
            @Value("${services.report.base-url:http://localhost:8085}") String baseUrl
    ) {
        return builder.baseUrl(baseUrl).build();
    }
}
