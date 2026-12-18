package com.pragma.bootcamp.infrastructure.entrypoints.mapper;

import com.pragma.bootcamp.domain.model.Bootcamp;
import com.pragma.bootcamp.domain.model.PageResult;
import com.pragma.bootcamp.infrastructure.entrypoints.dto.BootcampPageResponseDTO;
import com.pragma.bootcamp.infrastructure.entrypoints.dto.BootcampRequestDTO;
import com.pragma.bootcamp.infrastructure.entrypoints.dto.BootcampResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BootcampMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "capabilities", ignore = true)
    Bootcamp toDomain(BootcampRequestDTO dto);

    BootcampResponseDTO toResponseDTO(Bootcamp bootcamp);

    BootcampPageResponseDTO toPageResponseDTO(PageResult<Bootcamp> pageResult);
}
