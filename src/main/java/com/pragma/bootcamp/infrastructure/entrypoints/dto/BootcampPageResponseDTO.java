package com.pragma.bootcamp.infrastructure.entrypoints.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BootcampPageResponseDTO {
    private List<BootcampResponseDTO> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
