package com.pragma.bootcamp.domain.spi;

import com.pragma.bootcamp.domain.model.Bootcamp;
import reactor.core.publisher.Mono;

public interface ReportGatewayPort {
    Mono<Void> sendBootcampReportAsync(Bootcamp bootcamp, String messageId);
    Mono<Void> deleteBootcampReportAsync(Long bootcampId, String messageId);
}
