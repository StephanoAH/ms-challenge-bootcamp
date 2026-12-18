package com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.mapper;

import com.pragma.bootcamp.domain.model.Bootcamp;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BootcampEntityMapper {

    @Mapping(target = "capabilityIds", ignore = true)
    @Mapping(target = "capabilities", ignore = true)
    Bootcamp toModel(BootcampEntity entity);

    BootcampEntity toEntity(Bootcamp bootcamp);
}
