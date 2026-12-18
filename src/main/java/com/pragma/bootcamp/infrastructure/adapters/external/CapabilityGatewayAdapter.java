package com.pragma.bootcamp.infrastructure.adapters.external;

import com.pragma.bootcamp.domain.enums.TechnicalMessage;
import com.pragma.bootcamp.domain.exceptions.BusinessException;
import com.pragma.bootcamp.domain.exceptions.TechnicalException;
import com.pragma.bootcamp.domain.model.CapabilitySummary;
import com.pragma.bootcamp.domain.model.TechnologySummary;
import com.pragma.bootcamp.domain.spi.CapabilityGatewayPort;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
public class CapabilityGatewayAdapter implements CapabilityGatewayPort {

    private static final String X_MESSAGE_ID = "X-Message-Id";
    private static final ParameterizedTypeReference<ExtResponse<List<ExtCapabilityDTO>>> CAP_LIST_TYPE =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<ExtResponse<List<ExtBootcampCapabilitiesDTO>>> BATCH_TYPE =
            new ParameterizedTypeReference<>() {};

    private final WebClient capabilityWebClient;

    @Override
    public Flux<CapabilitySummary> getCapabilitiesByIds(List<Long> capabilityIds, String messageId) {
        if (capabilityIds == null || capabilityIds.isEmpty()) {
            return Flux.empty();
        }
        String ids = capabilityIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        return capabilityWebClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/capabilities").queryParam("ids", ids).build())
                .header(X_MESSAGE_ID, messageId != null ? messageId : "")
                .header("X-Internal-Call", "true")
                .retrieve()
                .bodyToMono(CAP_LIST_TYPE)
                .flatMapMany(resp -> Flux.fromIterable(resp != null && resp.getData() != null
                        ? resp.getData() : Collections.emptyList()))
                .map(this::toDomain)
                .onErrorMap(ex -> !(ex instanceof BusinessException),
                        ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Mono<Void> associateCapabilitiesToBootcamp(Long bootcampId, List<Long> capabilityIds, String messageId) {
        return capabilityWebClient.post()
                .uri("/api/v1/capabilities/bootcamps/{bootcampId}", bootcampId)
                .header(X_MESSAGE_ID, messageId != null ? messageId : "")
                .header("X-Internal-Call", "true")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("capabilityIds", capabilityIds))
                .retrieve()
                .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(),
                        resp -> Mono.error(new BusinessException(TechnicalMessage.CAPABILITIES_NOT_FOUND)))
                .toBodilessEntity()
                .then()
                .onErrorMap(ex -> !(ex instanceof BusinessException),
                        ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Flux<CapabilitySummary> getCapabilitiesByBootcampId(Long bootcampId, String messageId) {
        return capabilityWebClient.get()
                .uri("/api/v1/capabilities/bootcamps/{bootcampId}", bootcampId)
                .header(X_MESSAGE_ID, messageId != null ? messageId : "")
                .header("X-Internal-Call", "true")
                .retrieve()
                .bodyToMono(CAP_LIST_TYPE)
                .flatMapMany(resp -> Flux.fromIterable(resp != null && resp.getData() != null
                        ? resp.getData() : Collections.emptyList()))
                .map(this::toDomain)
                .onErrorMap(ex -> !(ex instanceof BusinessException),
                        ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Mono<Map<Long, List<CapabilitySummary>>> getCapabilitiesByBootcampIds(List<Long> bootcampIds, String messageId) {
        if (bootcampIds == null || bootcampIds.isEmpty()) {
            return Mono.just(Collections.emptyMap());
        }
        String ids = bootcampIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        return capabilityWebClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/capabilities/bootcamps").queryParam("bootcampIds", ids).build())
                .header(X_MESSAGE_ID, messageId != null ? messageId : "")
                .header("X-Internal-Call", "true")
                .retrieve()
                .bodyToMono(BATCH_TYPE)
                .map(resp -> {
                    List<ExtBootcampCapabilitiesDTO> list = resp != null && resp.getData() != null
                            ? resp.getData() : Collections.emptyList();
                    return list.stream().collect(Collectors.toMap(
                            ExtBootcampCapabilitiesDTO::getBootcampId,
                            item -> item.getCapabilities() == null
                                    ? Collections.<CapabilitySummary>emptyList()
                                    : item.getCapabilities().stream().map(this::toDomain).toList()
                    ));
                })
                .onErrorMap(ex -> !(ex instanceof BusinessException),
                        ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Mono<Void> deleteCapabilitiesByBootcampId(Long bootcampId, String messageId) {
        return capabilityWebClient.delete()
                .uri("/api/v1/capabilities/bootcamps/{bootcampId}", bootcampId)
                .header(X_MESSAGE_ID, messageId != null ? messageId : "")
                .header("X-Internal-Call", "true")
                .retrieve()
                .toBodilessEntity()
                .then()
                .onErrorMap(ex -> !(ex instanceof BusinessException),
                        ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    private CapabilitySummary toDomain(ExtCapabilityDTO dto) {
        List<TechnologySummary> techs = dto.getTechnologies() == null
                ? Collections.emptyList()
                : dto.getTechnologies().stream()
                .map(technology -> new TechnologySummary(technology.getId(), technology.getName()))
                .toList();
        return new CapabilitySummary(dto.getId(), dto.getName(), dto.getDescription(), techs);
    }

    @Data
    private static class ExtResponse<T> {
        private T data;
    }

    @Data
    private static class ExtTechnologyDTO {
        private Long id;
        private String name;
    }

    @Data
    private static class ExtCapabilityDTO {
        private Long id;
        private String name;
        private String description;
        private List<ExtTechnologyDTO> technologies;
    }

    @Data
    private static class ExtBootcampCapabilitiesDTO {
        private Long bootcampId;
        private List<ExtCapabilityDTO> capabilities;
    }
}
