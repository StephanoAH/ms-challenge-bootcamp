package com.pragma.bootcamp.domain.model;

import java.util.List;

public record CapabilitySummary(Long id, String name, String description, List<TechnologySummary> technologies) {
}
