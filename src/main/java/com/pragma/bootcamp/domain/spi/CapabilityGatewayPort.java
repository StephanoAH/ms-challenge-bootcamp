package com.pragma.bootcamp.domain.spi;

import com.pragma.bootcamp.domain.model.CapabilitySummary;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

public interface CapabilityGatewayPort {
    Flux<CapabilitySummary> getCapabilitiesByIds(List<Long> capabilityIds, String messageId);
    Mono<Void> associateCapabilitiesToBootcamp(Long bootcampId, List<Long> capabilityIds, String messageId);
    Flux<CapabilitySummary> getCapabilitiesByBootcampId(Long bootcampId, String messageId);
    Mono<Map<Long, List<CapabilitySummary>>> getCapabilitiesByBootcampIds(List<Long> bootcampIds, String messageId);
    Mono<Void> deleteCapabilitiesByBootcampId(Long bootcampId, String messageId);
}
