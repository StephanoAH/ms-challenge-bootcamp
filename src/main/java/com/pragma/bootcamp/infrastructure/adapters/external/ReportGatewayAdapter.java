package com.pragma.bootcamp.infrastructure.adapters.external;

import com.pragma.bootcamp.domain.model.Bootcamp;
import com.pragma.bootcamp.domain.model.CapabilitySummary;
import com.pragma.bootcamp.domain.spi.ReportGatewayPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Slf4j
public class ReportGatewayAdapter implements ReportGatewayPort {

    private static final String X_MESSAGE_ID = "X-Message-Id";
    private final WebClient reportWebClient;

    @Override
    public Mono<Void> sendBootcampReportAsync(Bootcamp bootcamp, String messageId) {
        List<CapabilitySummary> caps = bootcamp.capabilities() != null
                ? bootcamp.capabilities() : Collections.emptyList();
        long uniqueTechCount = caps.stream()
                .filter(capability -> capability.technologies() != null)
                .flatMap(capability -> capability.technologies().stream())
                .map(technology -> technology.id())
                .distinct()
                .count();

        Map<String, Object> payload = new HashMap<>();
        payload.put("bootcampId", bootcamp.id());
        payload.put("name", bootcamp.name());
        payload.put("description", bootcamp.description());
        payload.put("launchDate", bootcamp.launchDate().toString());
        payload.put("duration", bootcamp.duration());
        payload.put("capabilitiesCount", caps.size());
        payload.put("technologiesCount", (int) uniqueTechCount);
        payload.put("enrolledPersonsCount", 0);
        payload.put("capabilities", caps);
        payload.put("enrolledPersons", Collections.emptyList());

        return reportWebClient.post()
                .uri("/api/v1/reports/bootcamps")
                .header(X_MESSAGE_ID, messageId != null ? messageId : "")
                .header("X-Internal-Call", "true")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .toBodilessEntity()
                .then()
                .doOnError(ex -> log.warn("Fallo asíncrono enviando reporte de bootcampId={}: {}",
                        bootcamp.id(), ex.getMessage()))
                .onErrorResume(ex -> Mono.empty());
    }

    @Override
    public Mono<Void> deleteBootcampReportAsync(Long bootcampId, String messageId) {
        return reportWebClient.delete()
                .uri("/api/v1/reports/bootcamps/{bootcampId}", bootcampId)
                .header(X_MESSAGE_ID, messageId != null ? messageId : "")
                .header("X-Internal-Call", "true")
                .retrieve()
                .toBodilessEntity()
                .then()
                .doOnError(ex -> log.warn("Fallo asíncrono eliminando reporte de bootcampId={}: {}",
                        bootcampId, ex.getMessage()))
                .onErrorResume(ex -> Mono.empty());
    }
}
