package com.pragma.bootcamp;

import com.pragma.bootcamp.domain.api.BootcampServicePort;
import com.pragma.bootcamp.domain.model.CapabilitySummary;
import com.pragma.bootcamp.domain.model.TechnologySummary;
import com.pragma.bootcamp.domain.spi.BootcampPersistencePort;
import com.pragma.bootcamp.domain.spi.CapabilityGatewayPort;
import com.pragma.bootcamp.domain.spi.ReportGatewayPort;
import com.pragma.bootcamp.domain.usecase.BootcampUseCase;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.BootcampPersistenceAdapter;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampEntity;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.mapper.BootcampEntityMapper;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampRepository;
import com.pragma.bootcamp.infrastructure.entrypoints.RouterRest;
import com.pragma.bootcamp.infrastructure.entrypoints.dto.BootcampRequestDTO;
import com.pragma.bootcamp.infrastructure.entrypoints.handler.BootcampHandlerImpl;
import com.pragma.bootcamp.infrastructure.entrypoints.mapper.BootcampMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootcampEndToEndTest {

    @Mock
    private BootcampRepository bootcampRepository;

    @Mock
    private CapabilityGatewayPort capabilityGatewayPort;

    @Mock
    private ReportGatewayPort reportGatewayPort;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        BootcampEntityMapper entityMapper = Mappers.getMapper(BootcampEntityMapper.class);
        BootcampMapper entryMapper = Mappers.getMapper(BootcampMapper.class);

        BootcampPersistencePort persistencePort = new BootcampPersistenceAdapter(bootcampRepository, entityMapper);
        BootcampServicePort servicePort = new BootcampUseCase(persistencePort, capabilityGatewayPort, reportGatewayPort);
        BootcampHandlerImpl handler = new BootcampHandlerImpl(servicePort, entryMapper);
        RouterFunction<ServerResponse> router = new RouterRest().routerFunction(handler);

        webTestClient = WebTestClient.bindToRouterFunction(router).build();
    }

    @Test
    @DisplayName("HU 4 + HU 8 - Registra bootcamp válido (1-4 capacidades), responde 201 en español y dispara reporte asíncrono")
    void shouldRegisterBootcampAndTriggerAsyncReport() {
        List<Long> capIds = List.of(10L, 20L);
        List<CapabilitySummary> caps = List.of(
                new CapabilitySummary(10L, "Backend", "Desc", List.of(new TechnologySummary(1L, "Java"))),
                new CapabilitySummary(20L, "Cloud", "Desc", List.of(new TechnologySummary(2L, "Docker")))
        );

        when(bootcampRepository.findByName("Bootcamp Reactivo")).thenReturn(Mono.empty());
        when(capabilityGatewayPort.getCapabilitiesByIds(eq(capIds), any())).thenReturn(Flux.fromIterable(caps));
        when(bootcampRepository.save(any(BootcampEntity.class))).thenAnswer(inv -> {
            BootcampEntity e = inv.getArgument(0);
            return Mono.just(new BootcampEntity(1L, e.getName(), e.getDescription(), e.getLaunchDate(), e.getDuration()));
        });
        when(capabilityGatewayPort.associateCapabilitiesToBootcamp(eq(1L), eq(capIds), any())).thenReturn(Mono.empty());
        lenient().when(reportGatewayPort.sendBootcampReportAsync(any(), any())).thenReturn(Mono.empty());

        webTestClient.post()
                .uri(RouterRest.BOOTCAMPS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new BootcampRequestDTO("Bootcamp Reactivo", "WebFlux y Hexagonal",
                        LocalDate.of(2026, 6, 1), 60, capIds))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.code").isEqualTo("201")
                .jsonPath("$.message").isEqualTo("Bootcamp creado exitosamente")
                .jsonPath("$.data.id").isEqualTo(1)
                .jsonPath("$.data.capabilities.length()").isEqualTo(2);
    }

    @Test
    @DisplayName("HU 4 - Rechaza bootcamp con más de 4 capacidades con 400 en español")
    void shouldRejectMoreThan4Capabilities() {
        webTestClient.post()
                .uri(RouterRest.BOOTCAMPS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new BootcampRequestDTO("Bootcamp Grande", "Desc",
                        LocalDate.of(2026, 6, 1), 30, List.of(1L, 2L, 3L, 4L, 5L)))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("400")
                .jsonPath("$.message").isEqualTo("Un bootcamp puede tener máximo 4 capacidades asociadas");
    }

    @Test
    @DisplayName("HU 5 - Lista bootcamps ordenados por cantidad de capacidades descendente con capacidades y tecnologías")
    void shouldListBootcampsSortedByCapabilityCountDesc() {
        when(bootcampRepository.findAll()).thenReturn(Flux.just(
                new BootcampEntity(1L, "Bootcamp Corto", "Desc", LocalDate.of(2026, 5, 1), 30),
                new BootcampEntity(2L, "Bootcamp Full", "Desc", LocalDate.of(2026, 6, 1), 90)
        ));
        when(capabilityGatewayPort.getCapabilitiesByBootcampIds(eq(List.of(1L, 2L)), any()))
                .thenReturn(Mono.just(Map.of(
                        1L, List.of(new CapabilitySummary(10L, "Backend", "D", List.of(new TechnologySummary(1L, "Java")))),
                        2L, List.of(
                                new CapabilitySummary(10L, "Backend", "D", List.of(new TechnologySummary(1L, "Java"))),
                                new CapabilitySummary(20L, "Frontend", "D", List.of(new TechnologySummary(2L, "Angular")))
                        )
                )));

        webTestClient.get()
                .uri(RouterRest.BOOTCAMPS_PATH + "?page=0&size=10&sortBy=capabilityCount&sortDirection=desc")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo("200")
                .jsonPath("$.data.content[0].name").isEqualTo("Bootcamp Full")
                .jsonPath("$.data.content[0].capabilities.length()").isEqualTo(2)
                .jsonPath("$.data.content[0].capabilities[1].technologies[0].name").isEqualTo("Angular");
    }

    @Test
    @DisplayName("HU 6 - Elimina bootcamp delegando limpieza de capacidades/tecnologías huérfanas y reporte")
    void shouldDeleteBootcampAndDelegateOrphanCleanup() {
        when(bootcampRepository.findById(1L))
                .thenReturn(Mono.just(new BootcampEntity(1L, "Bootcamp 1", "Desc", LocalDate.of(2026, 6, 1), 30)));
        when(capabilityGatewayPort.deleteCapabilitiesByBootcampId(eq(1L), any())).thenReturn(Mono.empty());
        when(bootcampRepository.deleteById(1L)).thenReturn(Mono.empty());
        lenient().when(reportGatewayPort.deleteBootcampReportAsync(eq(1L), any())).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/v1/bootcamps/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo("200")
                .jsonPath("$.message").isEqualTo("Bootcamp y sus capacidades/tecnologías sin referencias eliminados exitosamente");

        verify(capabilityGatewayPort).deleteCapabilitiesByBootcampId(eq(1L), any());
        verify(bootcampRepository).deleteById(1L);
    }
}
