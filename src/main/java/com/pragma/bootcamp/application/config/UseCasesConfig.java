package com.pragma.bootcamp.application.config;

import com.pragma.bootcamp.domain.api.BootcampServicePort;
import com.pragma.bootcamp.domain.spi.BootcampPersistencePort;
import com.pragma.bootcamp.domain.spi.CapabilityGatewayPort;
import com.pragma.bootcamp.domain.spi.ReportGatewayPort;
import com.pragma.bootcamp.domain.usecase.BootcampUseCase;
import com.pragma.bootcamp.infrastructure.adapters.external.CapabilityGatewayAdapter;
import com.pragma.bootcamp.infrastructure.adapters.external.ReportGatewayAdapter;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.BootcampPersistenceAdapter;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.mapper.BootcampEntityMapper;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class UseCasesConfig {

    private final BootcampRepository repository;
    private final BootcampEntityMapper mapper;

    @Bean
    public BootcampPersistencePort bootcampPersistencePort() {
        return new BootcampPersistenceAdapter(repository, mapper);
    }

    @Bean
    public CapabilityGatewayPort capabilityGatewayPort(@Qualifier("capabilityWebClient") WebClient capabilityWebClient) {
        return new CapabilityGatewayAdapter(capabilityWebClient);
    }

    @Bean
    public ReportGatewayPort reportGatewayPort(@Qualifier("reportWebClient") WebClient reportWebClient) {
        return new ReportGatewayAdapter(reportWebClient);
    }

    @Bean
    public BootcampServicePort bootcampServicePort(BootcampPersistencePort persistencePort,
                                                   CapabilityGatewayPort capabilityGatewayPort,
                                                   ReportGatewayPort reportGatewayPort) {
        return new BootcampUseCase(persistencePort, capabilityGatewayPort, reportGatewayPort);
    }
}
