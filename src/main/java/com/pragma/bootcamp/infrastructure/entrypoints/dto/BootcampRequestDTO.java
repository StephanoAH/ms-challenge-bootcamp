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
public class BootcampRequestDTO {
    private String name;
    private String description;
    private LocalDate launchDate;
    private Integer duration;
    private List<Long> capabilityIds;
}
