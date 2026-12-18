package com.pragma.bootcamp.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Datos requeridos para registrar un nuevo bootcamp (solo ADMIN)")
public class BootcampRequestDTO {

    @Schema(description = "Nombre único del bootcamp", example = "Bootcamp Java Reactivo", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Descripción del bootcamp", example = "Formación intensiva en Spring WebFlux y arquitectura hexagonal", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "Fecha de lanzamiento (YYYY-MM-DD)", example = "2026-06-01", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate launchDate;

    @Schema(description = "Duración en semanas", example = "12", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer duration;

    @Schema(description = "IDs de capacidades asociadas (entre 1 y 4)", example = "[1, 2]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> capabilityIds;
}
