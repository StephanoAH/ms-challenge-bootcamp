package com.pragma.bootcamp.domain.model;

import java.time.LocalDate;
import java.util.List;

public record Bootcamp(
        Long id,
        String name,
        String description,
        LocalDate launchDate,
        Integer duration,
        List<Long> capabilityIds,
        List<CapabilitySummary> capabilities
) {
}
