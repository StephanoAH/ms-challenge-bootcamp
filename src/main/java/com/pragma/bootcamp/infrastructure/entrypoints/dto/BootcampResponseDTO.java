package com.pragma.bootcamp.infrastructure.entrypoints.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BootcampResponseDTO {
    private Long id;
    private String name;
    private String description;
    private LocalDate launchDate;
    private Integer duration;
    private List<CapabilitySummaryDTO> capabilities;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CapabilitySummaryDTO {
        private Long id;
        private String name;
        private List<TechnologySummaryDTO> technologies;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TechnologySummaryDTO {
        private Long id;
        private String name;
    }
}
